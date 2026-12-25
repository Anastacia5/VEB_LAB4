// управление окном подтверждения очистки
const modal = document.getElementById('clear-modal');
const openButton = document.getElementById('open-clear-modal');
const cancelButton = document.getElementById('cancel-clear');

function openModal() {
    modal.classList.add('open');
    modal.setAttribute('aria-hidden', 'false');
    cancelButton.focus();
}
function closeModal() {
    modal.classList.remove('open');
    modal.setAttribute('aria-hidden', 'true');
    openButton.focus();
}

openButton.addEventListener('click', openModal);
cancelButton.addEventListener('click', closeModal);
modal.addEventListener('click', (event) => {
    if (event.target === modal) closeModal();
});
document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && modal.classList.contains('open')) closeModal();
});
