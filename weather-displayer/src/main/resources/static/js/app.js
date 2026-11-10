(() => {
    "use strict";

    const CLOSE_MS = 280;
    const LOADING_HTML = "<div class=\"loading\"><div class=\"spinner-ring\"></div></div>";
    const root = document.getElementById("modal-root");
    const input = document.getElementById("locationName");
    const searchBtn = document.getElementById("searchbtn");

    let sheet = null;
    let origin = null;
    let requestId = 0;

    function redirectOrReload(res) {
        const url = res.headers.get("X-Redirect");
        if (url) location.assign(url);
        else location.reload();
    }

    function mount(from) {
        root.innerHTML = '<div class="overlay">' +
            '<div class="backdrop" data-close></div>' +
            '<div class="sheet" role="dialog" aria-modal="true" aria-label="Weather data" tabindex="-1"></div>' +
            '</div>';
        sheet = root.querySelector(".sheet");
        origin = from;

        const button = from.getBoundingClientRect();
        const panel = sheet.getBoundingClientRect();
        sheet.style.setProperty('--ox', `${button.left + button.width / 2 - panel.left}px`);
        sheet.style.setProperty('--oy', `${button.top + button.height / 2 - panel.top}px`);
    }

    async function openModal(name, from) {
        console.log("open model called");
        const id = ++requestId;
        mount(from);
        sheet.innerHTML = LOADING_HTML;
        sheet.focus();

        try {
            const res = await fetch(`/getWeatherPreview?name=${encodeURIComponent(name)}`);
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            const html = await res.text();
            if (id !== requestId) return;
            sheet.innerHTML = html;
            sheet.querySelector('[data-add], [data-close]')?.focus();
        } catch (err) {
            console.error("Could not load weather data", err);
            if (id === requestId) closeModal();
        }
    }

    function closeModal() {
        if (!sheet) return;
        sheet.classList.add("is-closing");
        root.firstElementChild.classList.add("is-closing");
        const closing = sheet;
        sheet = null;
        requestId++;
        setTimeout(() => {if (!sheet && root.contains(closing)) root.innerHTML = "";}, CLOSE_MS);
        if (origin?.isConnected) origin.focus();
    }

    function search() {
        const name = input.value.trim();
        if (name) openModal(name, searchBtn);
    }

    async function addLocation(name, zoneId) {
        const res = await fetch('/locations', {
            method: 'POST',
            body: new URLSearchParams({ name, zoneId }),
        });
        if (res.ok) redirectOrReload(res);
        else closeModal();
    }

    async function deleteLocation(name, button) {
        const res = await fetch(`/locations?name=${encodeURIComponent(name)}`, {
            method: 'DELETE',
        });
        if (!res.ok) throw new Error("cannot delete");

        const redirect = res.headers.get("X-Redirect");
        if (redirect) {
            window.location.href = redirect;
        } else {
            button.parentElement.remove();
        }
    }

    searchBtn.addEventListener("click", search);
    input.addEventListener("keydown", (e) => {if(e.key === "Enter") search();});

    document.addEventListener("click", (e) => {
       const view = e.target.closest("[data-view]");
       if (view) return openModal(view.dataset.view, view);
       const del = e.target.closest("[data-delete]");
       if (del) return deleteLocation(del.dataset.delete, del);
    });

    root.addEventListener("click", (e) => {
        const add = e.target.closest("[data-add]");
        if (add) return addLocation(add.dataset.name, add.dataset.zoneid);
        if (e.target.closest("[data-close]")) {
            const wasError = Boolean(root.querySelector('[role="alert"]'));
            closeModal();
            if (wasError) input.select();
        }
    });

    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape" && sheet) closeModal();
    });
})();

