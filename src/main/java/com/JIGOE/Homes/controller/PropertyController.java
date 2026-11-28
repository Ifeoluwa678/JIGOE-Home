package com.JIGOE.Homes.controller;


import com.JIGOE.Homes.model.Property;
import com.JIGOE.Homes.service.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    @GetMapping("/")
    public String viewHoePage(Model model){
        List<Property> availableProperties = propertyService.getAllAvailableProperties();
        model.addAttribute("properties", availableProperties);
        return "index";

    }

    @GetMapping("/properties/{id}")
    public String viewPropertyDetails(@PathVariable Long id, Model model){
        Property property = propertyService.getPropertyById(id);
        model.addAttribute("property", property);
        return "property-details";

    }


    @GetMapping("/dashboard")
    public String viewDashboard(Model model, Principal principal) {

        List<Property> myProperties = propertyService.getPropertiesByListerEmail(principal.getName());
        model.addAttribute("properties", myProperties);
        return "dashboard";
    }

    // 4. Show "Add New House" form
    @GetMapping("/dashboard/properties/new")
    public String showCreatePropertyForm(Model model) {
        model.addAttribute("property", new Property());
        return "add-property";
    }


    @PostMapping("/dashboard/properties")
    public String createProperty(@ModelAttribute("property") Property property,
                                 @RequestParam("imageFiles") List<MultipartFile> imageFiles,
                                 Principal principal) {
        propertyService.createProperty(property, imageFiles, principal.getName());
        return "redirect:/dashboard?created";
    }
}
