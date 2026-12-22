import Image from "next/image";
import Link from "next/link";
import { GrillaProductos } from "@/componentes/GrillaProductos";
import { Portada } from "@/componentes/Portada";
import { Preguntas } from "@/componentes/Preguntas";
import { destacados, listarCategorias } from "@/servicios/catalogo";

/** Imagen de muestra de cada categoría. El backend no guarda imágenes de categorías. */
const IMAGENES = ["remeras", "camisas", "buzos", "abrigos", "pantalones", "polleras", "vestidos", "accesorios"];

export default async function Inicio() {
  const [categorias, mujer, hombre] = await Promise.all([
    listarCategorias(),
    destacados({ sexo: "MUJER" }),
    destacados({ sexo: "HOMBRE" }),
  ]);

  return (
    <>
      <Portada
        principal
        imagen="portada"
        antetitulo="Nueva temporada"
        titulo="Prendas para quedarse"
        enlaces={[
          { texto: "Ver Mujer", href: "/catalogo?sexo=MUJER" },
          { texto: "Ver Hombre", href: "/catalogo?sexo=HOMBRE" },
        ]}
      />

      <section className="bg-crema py-16 lg:py-24">
        <div className="contenedor">
          <p className="antetitulo mb-2 text-center text-cobre">Categorías</p>
          <h2 className="titulo mx-auto mb-10 max-w-lg text-center">Explorá la colección completa</h2>
          <ul className="grid grid-cols-2 gap-x-2 gap-y-6 lg:grid-cols-4 lg:gap-x-4 lg:gap-y-10">
            {categorias.map(({ id, nombre }, i) => (
              <li key={id}>
                <Link href={`/catalogo?categoria=${id}`} className="group block text-center">
                  <div className="relative mb-4 aspect-4/5 overflow-hidden">
                    <Image src={`/muestra/categoria-${IMAGENES[i]}.webp`} alt="" fill sizes="(min-width: 64rem) 25vw, 50vw" className="object-cover transition-transform duration-700 group-hover:scale-105" />
                  </div>
                  {nombre}
                </Link>
              </li>
            ))}
          </ul>
        </div>
      </section>

      <Seleccion antetitulo="Mujer" titulo="Elegidos de la temporada" enlace="Descubrir Mujer" href="/catalogo?sexo=MUJER">
        <GrillaProductos productos={mujer} />
      </Seleccion>

      <Portada
        imagen="hombre"
        antetitulo="Hombre"
        titulo="Capas para el día entero"
        enlaces={[
          { texto: "Ver Abrigos", href: "/catalogo?sexo=HOMBRE&categoria=4" },
          { texto: "Ver Camisas", href: "/catalogo?sexo=HOMBRE&categoria=2" },
        ]}
      />

      <Seleccion antetitulo="Hombre" titulo="Esenciales de todos los días" enlace="Descubrir Hombre" href="/catalogo?sexo=HOMBRE">
        <GrillaProductos productos={hombre} />
      </Seleccion>

      <div className="border-t border-linea">
        <Preguntas />
      </div>
    </>
  );
}

interface SeleccionProps {
  antetitulo: string;
  titulo: string;
  enlace: string;
  href: string;
  children: React.ReactNode;
}

function Seleccion({ antetitulo, titulo, enlace, href, children }: SeleccionProps) {
  return (
    <section className="contenedor py-16 text-center lg:py-24">
      <p className="antetitulo mb-2">{antetitulo}</p>
      <h2 className="titulo mb-10">{titulo}</h2>
      <div className="text-left">{children}</div>
      <Link href={href} className="boton mt-12">{enlace}</Link>
    </section>
  );
}
