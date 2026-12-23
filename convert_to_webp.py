"""Convert images in this script's directory and its subdirectories to WebP."""

from pathlib import Path

from PIL import Image, ImageOps, UnidentifiedImageError


def main():
    directory = Path(__file__).resolve().parent
    failed = False

    for source in sorted(directory.rglob("*")):
        if not source.is_file() or source.suffix.lower() == ".webp":
            continue

        try:
            image = Image.open(source)
        except UnidentifiedImageError:
            continue
        except OSError as error:
            print(f"Ошибка чтения {source.name}: {error}")
            failed = True
            continue

        with image:
            destination = source.with_suffix(".webp")
            if destination.exists():
                print(f"Пропуск {source.name}: {destination.name} уже существует")
                continue

            try:
                if getattr(image, "is_animated", False):
                    image.save(destination, format="WEBP", quality=85, save_all=True)
                else:
                    corrected = ImageOps.exif_transpose(image)
                    mode = "RGBA" if "A" in corrected.getbands() or "transparency" in corrected.info else "RGB"
                    corrected.convert(mode).save(destination, format="WEBP", quality=85)
                print(f"{source.name} → {destination.name}")
            except (OSError, ValueError) as error:
                destination.unlink(missing_ok=True)
                print(f"Ошибка преобразования {source.name}: {error}")
                failed = True

    return int(failed)


if __name__ == "__main__":
    raise SystemExit(main())
