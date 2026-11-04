async function send(url, options) {
    const res = await fetch(url, options);
    if (!res.ok) throw new Error(await res.text());

    const redirect = res.headers.get("X-Redirect");
    if (redirect) {
        window.location.href = redirect;
        return null;
    }
    return await res.text();
}

document.getElementById("cityForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const name = document.getElementById("cityName").value.trim();
    if (!name) return;

    try {
        await send("/cities",
            {
                method: "POST",
                body: new URLSearchParams({name})
            });
    } catch (e) {
        document.getElementById("cityError").textContent = e.message;
    }
})

document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".js-delete-city").forEach(button => {
        button.addEventListener("click", async (e) => {
            button.disabled = true;
            try {
                const res = await fetch("/cities?name=" + encodeURIComponent(button.dataset.city),
                    {method: "DELETE"});
                if (!res.ok) throw new Error("cannot delete");

                const redirect = res.headers.get("X-Redirect");
                if (redirect) {
                    window.location.href = redirect;
                } else {
                    button.parentElement.remove();
                }
            } catch (e) {
                button.disabled = false;
                console.error(e);
            }
        })
    })
})

