(() => {
    const $ = (s) => document.querySelector(s);
    const grid = $('#listings');
    const savedToggle = $('#saved-toggle');

    // Saved homes only make sense when there are listings
    if (!grid) {
        savedToggle.hidden = true;
        return;
    }

    const cards = [...grid.querySelectorAll('.property-card')];
    const naira = (n) => '₦' + Math.round(n).toLocaleString('en-NG');
    const num = (v) => Number(v) || 0;

    const KEY = 'jigoe-saved';
    let saved = new Set();
    try {
        saved = new Set(JSON.parse(localStorage.getItem(KEY)) || []);
    } catch (e) { /* storage blocked or damaged: start empty */ }
    // Forget homes that are no longer listed
    const listed = new Set(cards.map((c) => c.dataset.id));
    saved = new Set([...saved].filter((id) => listed.has(id)));

    let type = '';
    let savedOnly = false;
    let lastSort;

    const unique = (key) => [...new Set(cards.map((c) => (c.dataset[key] || '').trim()).filter(Boolean))].sort();

    unique('city').forEach((city) => $('#city').add(new Option(city, city)));

    unique('type').forEach((t) => {
        const chip = document.createElement('button');
        chip.type = 'button';
        chip.className = 'chip';
        chip.dataset.type = t;
        chip.textContent = t;
        chip.setAttribute('aria-pressed', 'false');
        $('#types').append(chip);
    });

    const max = $('#max');
    const top = Math.ceil(Math.max(...cards.map((c) => num(c.dataset.rent))) / 10000) * 10000;
    max.max = top;
    max.value = top;

    cards.forEach((c) => {
        const d = c.dataset;
        c.querySelector('.move-in').textContent =
            naira(num(d.rent) + num(d.caution) + num(d.agent) + num(d.other));
        c.querySelector('.heart').setAttribute('aria-pressed', saved.has(d.id));
    });

    function render() {
        const words = $('#q').value.toLowerCase().split(/[\s,]+/).filter(Boolean);
        const city = $('#city').value;
        const beds = num($('#beds').value);
        const limit = num(max.value);
        const sort = $('#sort').value;

        $('#max-value').textContent = limit >= top ? 'Any' : naira(limit);
        $('#saved-count').textContent = saved.size;
        savedToggle.setAttribute('aria-pressed', savedOnly);

        const reorder = sort !== lastSort;
        let shown = 0;
        [...cards]
            .sort((a, b) => {
                if (sort === 'low') return a.dataset.rent - b.dataset.rent;
                if (sort === 'high') return b.dataset.rent - a.dataset.rent;
                return b.dataset.id - a.dataset.id;
            })
            .forEach((c) => {
                const d = c.dataset;
                const text = [d.title, d.area, d.city, d.landmark].join(' ').toLowerCase();
                // The saved view shows every saved home, whatever the filters say
                const match = savedOnly
                    ? saved.has(d.id)
                    : words.every((w) => text.includes(w))
                        && (!city || (d.city || '').trim() === city)
                        && num(d.beds) >= beds
                        && num(d.rent) <= limit
                        && (!type || (d.type || '').trim() === type);
                c.hidden = !match;
                if (match) shown++;
                // Only move cards when the order changes, so focus is not lost
                if (reorder) grid.append(c);
            });
        lastSort = sort;

        $('#result-count').textContent = shown + (savedOnly ? ' saved' : shown === 1 ? ' home' : ' homes');
        $('#no-results').hidden = shown > 0;
        $('#no-results-text').textContent = savedOnly
            ? 'No saved homes yet. Tap the heart on a listing to save it.'
            : 'No homes match these filters.';
    }

    function reset() {
        $('#q').value = '';
        $('#city').value = '';
        $('#beds').value = '0';
        max.value = top;
        type = '';
        savedOnly = false;
        pressType();
        render();
    }

    function pressType() {
        document.querySelectorAll('#types .chip').forEach((c) =>
            c.setAttribute('aria-pressed', c.dataset.type === type));
    }

    // Using any filter leaves the saved view
    ['#q', '#city', '#beds', '#max'].forEach((s) =>
        $(s).addEventListener('input', () => { savedOnly = false; render(); }));
    $('#sort').addEventListener('input', render);

    $('#types').addEventListener('click', (e) => {
        const chip = e.target.closest('.chip');
        if (!chip) return;
        type = chip.dataset.type;
        savedOnly = false;
        pressType();
        render();
    });

    savedToggle.addEventListener('click', () => {
        savedOnly = !savedOnly;
        render();
        if (savedOnly) grid.closest('main').scrollIntoView();
    });

    $('#reset').addEventListener('click', reset);

    // Booking
    const dialog = $('#booking');
    const form = $('#booking-form');
    const date = $('#date');
    let chosen;

    grid.addEventListener('click', (e) => {
        const card = e.target.closest('.property-card');
        const heart = e.target.closest('.heart');

        if (heart) {
            const id = card.dataset.id;
            saved.has(id) ? saved.delete(id) : saved.add(id);
            heart.setAttribute('aria-pressed', saved.has(id));
            try {
                localStorage.setItem(KEY, JSON.stringify([...saved]));
            } catch (err) { /* still saved until the page closes */ }
            render();
            if (card.hidden) savedToggle.focus();
        }

        if (e.target.closest('.book')) {
            chosen = card.dataset;
            form.reset();
            const now = new Date();
            // Today in the visitor's own time zone, as YYYY-MM-DD
            date.min = new Date(now - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
            $('#booking-home').textContent = `${chosen.title}, ${chosen.area}, ${chosen.city}`;
            dialog.showModal();
        }
    });

    $('#cancel').addEventListener('click', () => dialog.close());

    form.addEventListener('submit', (e) => {
        e.preventDefault();
        const name = $('#visitor').value.trim();
        if (!name) {
            $('#visitor').value = '';
            form.reportValidity();
            return;
        }
        // wa.me needs the country code: 0801... becomes 234801...
        const phone = (chosen.phone || '').replace(/\D/g, '').replace(/^0/, '234');
        const message = `Hello ${chosen.lister}, my name is ${name}. I would like to inspect `
            + `"${chosen.title}" (${chosen.area}, ${chosen.city}) listed on Jigoe Homes. `
            + `Preferred date: ${date.value}, time: ${$('#time').value}.`;
        window.open(`https://wa.me/${phone}?text=${encodeURIComponent(message)}`, '_blank', 'noopener');
        dialog.close();
    });

    render();
})();
