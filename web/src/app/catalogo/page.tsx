import type { Metadata } from "next";
import Link from "next/link";
import { Suspense } from "react";
import { Filtros } from "@/componentes/Filtros";
import { GrillaProductos } from "@/componentes/GrillaProductos";
import { listarCategorias, listarProductos, opcionesDeFiltros } from "@/servicios/catalogo";
import type { Categoria } from "@/tipos/api";
import type { Filtros as Valores } from "@/tipos/filtros";

export const metadata: Metadata = { title: "Catálogo" };

type Parametros = PageProps<"/catalogo">["searchParams"];

export default function PaginaCatalogo({ searchParams }: PageProps<"/catalogo">) {
  return (
    <div className="contenedor min-h-[70vh] pt-8 pb-20 lg:pt-14">
      <Suspense fallback={<p className="py-20 text-center text-gris">Cargando productos…</p>}>
        <Catalogo searchParams={searchParams} />
      </Suspense>
    </div>
  );
}

async function Catalogo({ searchParams }: { searchParams: Parametros }) {
  const filtros = leerFiltros(await searchParams);
  const [resultado, categorias, opciones] = await Promise.all([
    listarProductos(filtros),
    listarCategorias(),
    opcionesDeFiltros(),
  ]);
  const { contenido, pagina, totalElementos, totalPaginas } = resultado;

  return (
    <>
      <h1 className="titulo text-center">{titular(filtros, categorias)}</h1>
      <div className="mt-6 mb-5 flex items-center justify-between border-b border-linea pb-2 text-sm">
        <p className="text-gris">{totalElementos === 1 ? "1 producto" : `${totalElementos} productos`}</p>
        <Filtros valores={filtros} categorias={categorias} {...opciones} />
      </div>

      {contenido.length > 0 ? (
        <GrillaProductos productos={contenido} />
      ) : (
        <div className="py-20 text-center">
          <p className="mb-8">No encontramos productos con esa búsqueda. Probá con otras palabras o menos filtros.</p>
          <Link href="/catalogo" className="boton">Ver todo el catálogo</Link>
        </div>
      )}

      {totalPaginas > 1 && (
        <nav aria-label="Páginas" className="mt-16 flex items-center justify-center gap-2">
          {Array.from({ length: totalPaginas }, (_, i) => (
            <Link
              key={i}
              href={direccion(filtros, i)}
              aria-label={`Página ${i + 1}`}
              aria-current={i === pagina ? "page" : undefined}
              className="flex size-11 items-center justify-center rounded-full hover:bg-papel aria-[current]:bg-tinta aria-[current]:text-white"
            >
              {i + 1}
            </Link>
          ))}
        </nav>
      )}
    </>
  );
}

/** Pasa la dirección a filtros e ignora los valores que no sirven. */
function leerFiltros(parametros: Awaited<Parametros>): Valores {
  const texto = (nombre: string) => {
    const valor = parametros[nombre];
    return (Array.isArray(valor) ? valor[0] : valor)?.trim() || undefined;
  };
  const sexo = texto("sexo");
  const orden = texto("orden");
  return {
    q: texto("q"),
    categoria: Number(texto("categoria")) || undefined,
    sexo: sexo === "MUJER" || sexo === "HOMBRE" ? sexo : undefined,
    color: texto("color"),
    talle: texto("talle"),
    orden: orden === "menor" || orden === "mayor" ? orden : undefined,
    pagina: Math.trunc(Number(texto("pagina")) || 1) - 1,
  };
}

/** Misma búsqueda en otra página. En la dirección, las páginas empiezan en 1. */
function direccion(filtros: Valores, pagina: number) {
  const valores = Object.entries({ ...filtros, pagina: pagina + 1 }).filter(([, valor]) => valor);
  return `/catalogo?${new URLSearchParams(valores.map(([nombre, valor]) => [nombre, String(valor)]))}`;
}

function titular({ q, categoria, sexo }: Valores, categorias: Categoria[]) {
  if (q) return `Resultados para “${q}”`;
  const nombre = categorias.find((c) => c.id === categoria)?.nombre;
  const publico = sexo && { MUJER: "Mujer", HOMBRE: "Hombre" }[sexo];
  if (nombre && publico) return `${nombre} de ${publico.toLowerCase()}`;
  return nombre ?? publico ?? "Toda la colección";
}
