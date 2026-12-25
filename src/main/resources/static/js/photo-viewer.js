const gallery = document.querySelector('[data-photo-gallery]');
const viewer = document.getElementById('photo-viewer');
const photoLink = 'a[href^="/images/"]:has(img)';
const image = document.getElementById('photo-viewer-image');
const count = document.getElementById('photo-viewer-count');
const previous = document.getElementById('photo-viewer-prev');
const next = document.getElementById('photo-viewer-next');
let photos = [];
let currentPhoto = 0;
let opener;

function showPhoto(index) {
    currentPhoto = (index + photos.length) % photos.length;
    const link = photos[currentPhoto];
    image.alt = link.querySelector('img').alt;
    image.src = link.href;
    count.textContent = `${currentPhoto + 1} / ${photos.length}`;
}

if (typeof viewer.showModal === 'function') {
    gallery.querySelectorAll(photoLink).forEach((link) => {
        link.addEventListener('click', (event) => {
            if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) {
                return;
            }
            event.preventDefault();
            opener = link;
            const group = link.closest('[data-photo-group]');
            const groupPhotos = group ? group.querySelectorAll(photoLink) : [link];
            const uniquePhotos = new Map(Array.from(groupPhotos, (photo) => [photo.href, photo]));
            uniquePhotos.set(link.href, link);
            photos = Array.from(uniquePhotos.values());
            previous.disabled = photos.length < 2;
            next.disabled = previous.disabled;
            showPhoto(photos.indexOf(link));
            viewer.showModal();
        });
    });

    previous.addEventListener('click', () => showPhoto(currentPhoto - 1));
    next.addEventListener('click', () => showPhoto(currentPhoto + 1));

    viewer.addEventListener('keydown', (event) => {
        if (photos.length > 1 && (event.key === 'ArrowLeft' || event.key === 'ArrowRight')) {
            event.preventDefault();
            showPhoto(currentPhoto + (event.key === 'ArrowLeft' ? -1 : 1));
        }
    });

    viewer.addEventListener('close', () => opener.focus());
}
