// Buscador de las tablas: filtra las filas mientras se escribe, sin distinguir mayúsculas ni acentos.
document.addEventListener("DOMContentLoaded", () => {
    const normalizar = (texto) => texto.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase();
    // En las fichas nuevas, los campos numéricos empiezan vacíos en lugar de con un 0
    document.querySelectorAll("form.nuevo input").forEach((campo) => {
        if (["number", "tel", "text"].includes(campo.type) && /^0([.,]0)?$/.test(campo.value)) campo.value = "";
    });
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
    });
});
