// Buscador de las tablas: filtra las filas mientras se escribe, sin distinguir mayúsculas ni acentos.
document.addEventListener("DOMContentLoaded", () => {
    const normalizar = (texto) => texto.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase();
    document.querySelectorAll(".busqueda input").forEach((campo) => {
        const filtrar = () => {
            const busqueda = normalizar(campo.value.trim());
            document.querySelectorAll("tbody tr").forEach((fila) => {
                const texto = [...fila.cells].filter((celda) => !celda.querySelector("a, form"))
                    .map((celda) => celda.textContent).join(" ");
                fila.hidden = !normalizar(texto).includes(busqueda);
            });
        };
        campo.addEventListener("input", filtrar);
        campo.closest(".busqueda").querySelector("button")?.addEventListener("click", filtrar);
    });
});
