package com.JIGOE.Homes.service;

import com.JIGOE.Homes.dao.PropertyDao;
import com.JIGOE.Homes.dao.UserDao;
import com.JIGOE.Homes.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyDao propertyDao;
    private final UserDao userDao;

    // Folder where uploaded house photos will be stored locally while developing
    private final String UPLOAD_DIR = "uploads/";

    // 1. Fetch only AVAILABLE properties for tenants on the home page
    public List<Property> getAllAvailableProperties() {
        return propertyDao.findByStatus(PropertyStatus.AVAILABLE);
    }

    // 2. Fetch one specific property by its ID when a tenant clicks on it
    public Property getPropertyById(Long id) {
        return propertyDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));
    }

    // 3. Fetch only properties belonging to the currently logged-in Agent/Owner
    public List<Property> getPropertiesByListerEmail(String email) {
        User lister = userDao.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return propertyDao.findByLister(lister);
    }

    // 4. Save a new property + its uploaded images
    public void createProperty(Property property, List<MultipartFile> imageFiles, String listerEmail) {
        User lister = userDao.findByEmail(listerEmail)
                .orElseThrow(() -> new RuntimeException("Lister not found"));

        property.setLister(lister);
        property.setStatus(PropertyStatus.AVAILABLE);

        // Process each uploaded image file
        if (imageFiles != null && !imageFiles.isEmpty()) {
            try {
                Files.createDirectories(Paths.get(UPLOAD_DIR));

                for (MultipartFile file : imageFiles) {
                    if (!file.isEmpty()) {
                        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                        Path filePath = Paths.get(UPLOAD_DIR + fileName);
                        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                        PropertyImage image = new PropertyImage();
                        image.setImageUrl("/uploads/" + fileName);
                        image.setProperty(property); // Links image back to this property
                        property.getImages().add(image);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload property images", e);
            }
        }

        // Because of CascadeType.ALL on Property.images, saving property also saves all PropertyImages!
        propertyDao.save(property);
    }
}
