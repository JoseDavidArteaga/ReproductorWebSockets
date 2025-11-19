const icons = document.querySelectorAll('#reactions i');

icons.forEach(icon => {
  icon.addEventListener('click', () => {
    // Quitar clase active a todos
    icons.forEach(i => i.classList.remove('active'));

    // Agregar clase active al que se clickeó
    icon.classList.add('active');

    // Mostrar en consola
    console.log(`Reacción seleccionada: ${icon.dataset.reaction}`);

    // Aplicar efecto glow
    handleReactionClick(icon);
  });
});

function handleReactionClick(icon) {

    // Efecto glow dorado
    icon.classList.add("gold-glow");

    setTimeout(() => {
        icon.classList.remove("gold-glow");
    }, 300);

}