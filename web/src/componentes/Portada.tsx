import { getImageProps } from "next/image";
import Link from "next/link";

interface Props {
  /** Nombre de la imagen en public/muestra, sin "-pc" ni "-movil". */
  imagen: string;
  antetitulo: string;
  titulo: string;
  enlaces: { texto: string; href: string }[];
  /** La portada va arriba de todo: el encabezado se ve transparente sobre ella. */
  principal?: boolean;
}

export function Portada({ imagen, antetitulo, titulo, enlaces, principal }: Props) {
  const comun = { alt: "", sizes: "100vw" };
  const pc = getImageProps({ ...comun, src: `/muestra/${imagen}-pc.webp`, width: 2400, height: 1350 }).props;
  const { srcSet, ...movil } = getImageProps({
    ...comun,
    src: `/muestra/${imagen}-movil.webp`,
    width: 1080,
    height: 1700,
    loading: principal ? "eager" : "lazy",
    fetchPriority: principal ? "high" : "auto",
  }).props;
  const Titulo = principal ? "h1" : "h2";

  return (
    <section
      className="relative isolate flex h-[88svh] min-h-[32rem] items-end justify-center overflow-hidden bg-tinta text-white"
    >
      <picture>
        <source media="(min-width: 48rem)" srcSet={pc.srcSet} sizes="100vw" />
        <img {...movil} srcSet={srcSet} alt="" className="absolute inset-0 -z-20 size-full object-cover object-top" />
      </picture>
      <div className="absolute inset-0 -z-10 bg-linear-to-b from-black/55 via-transparent via-25% to-black/75" />
      <div className="px-5 pb-12 text-center lg:pb-16">
        <p className="antetitulo mb-2">{antetitulo}</p>
        <Titulo className="titulo mb-5">{titulo}</Titulo>
        <div className="flex flex-wrap justify-center gap-x-6 gap-y-3">
          {enlaces.map(({ texto, href }) => (
            <Link key={href} href={href} className="enlace">{texto}</Link>
          ))}
        </div>
      </div>
    </section>
  );
}
