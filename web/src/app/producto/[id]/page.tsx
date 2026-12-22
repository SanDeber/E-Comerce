import type { Metadata } from "next";
import Image from "next/image";
import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import { CompraProducto } from "@/componentes/CompraProducto";
import { GrillaProductos } from "@/componentes/GrillaProductos";
import { Desplegable, Preguntas } from "@/componentes/Preguntas";
import { destacados, listarProductos, obtenerProducto } from "@/servicios/catalogo";
import type { Producto } from "@/tipos/api";
import { precio, tono } from "@/utilidades/formato";

type Propiedades = PageProps<"/producto/[id]">;

export async function generateStaticParams() {
  const { contenido } = await listarProductos({ tamanio: 100 });
  return contenido.map(({ id }) => ({ id: String(id) }));
}

export async function generateMetadata({ params }: Propiedades): Promise<Metadata> {
  const producto = await obtenerProducto(Number((await params).id));
  if (!producto) return { title: "Producto no encontrado" };
  return {
    title: `${producto.nombre}, ${producto.color}`,
    description: producto.descripcion,
  };
}

export default function PaginaProducto({ params }: Propiedades) {
  return (
    <Suspense fallback={<div className="min-h-dvh" />}>
      <Detalle params={params} />
    </Suspense>
  );
}

async function Detalle({ params }: { params: Propiedades["params"] }) {
  const producto = await obtenerProducto(Number((await params).id));
  if (!producto) notFound();

  // Primero los de la misma categoría; si no alcanzan, se completa con el resto.
  const propios = [producto.id, ...producto.variantes.map((v) => v.id)];
  const cercanos = await destacados({ categoria: producto.categoria.id }, 5);
  const otros = await destacados({ sexo: producto.sexo === "UNISEX" ? undefined : producto.sexo }, 10);
  const relacionados = [...new Map([...cercanos, ...otros].map((p) => [p.id, p])).values()]
    .filter((p) => !propios.includes(p.id))
    .slice(0, 4);

  return (
    <>
      <article className="grid lg:grid-cols-[minmax(0,1.7fr)_minmax(22rem,1fr)]">
        <Galeria producto={producto} />
        <div className="px-5 py-8 lg:px-14 lg:py-16">
          <div className="mx-auto max-w-md space-y-7 lg:sticky lg:top-[calc(var(--alto-encabezado)+3rem)]">
            <header>
              <Link href={`/catalogo?categoria=${producto.categoria.id}`} className="antetitulo text-gris">
                {producto.categoria.nombre}
              </Link>
              <h1 className="mt-2 text-2xl leading-8">{producto.nombre}</h1>
              <p className="mt-2 text-lg">{precio(producto.precio)}</p>
            </header>
            <Colores producto={producto} />
            {/* La key reinicia el talle elegido al cambiar de color. */}
            <CompraProducto key={producto.id} producto={producto} />
            {producto.descripcion && (
              <div className="border-t border-linea">
                <Desplegable titulo="Descripción" abierto>{producto.descripcion}</Desplegable>
              </div>
            )}
          </div>
        </div>
      </article>

      {relacionados.length > 0 && (
        <section className="contenedor pt-16 lg:pt-24">
          <h2 className="titulo mb-10 text-center">También te puede interesar</h2>
          <GrillaProductos productos={relacionados} />
        </section>
      )}
      <Preguntas />
    </>
  );
}

/** En el celular las fotos se deslizan; en PC se ven todas juntas. */
function Galeria({ producto: { imagenes, nombre, color } }: { producto: Producto }) {
  return (
    <ul aria-label="Fotos del producto" tabIndex={0} className="flex snap-x snap-mandatory gap-1 overflow-x-auto lg:grid lg:grid-cols-2 lg:overflow-visible">
      {imagenes.map(({ referencia, url }, i) => (
        <li key={referencia} className="relative aspect-4/5 w-[90%] shrink-0 snap-start bg-papel only:w-full lg:w-full lg:nth-3:col-span-2 lg:nth-3:aspect-square lg:only:col-span-2">
          <Image
            src={url}
            alt={`${nombre}, ${color}, foto ${i + 1}`}
            fill
            loading={i === 0 ? "eager" : "lazy"}
            sizes="(min-width: 64rem) 63vw, 90vw"
            className="object-cover"
          />
        </li>
      ))}
    </ul>
  );
}

/** Cada color es otro producto. A los que no tienen stock no se puede entrar. */
function Colores({ producto }: { producto: Producto }) {
  const actual = { id: producto.id, color: producto.color, stock: producto.stock };
  const colores = [actual, ...producto.variantes].sort((a, b) => a.id - b.id);
  const circulo = (color: string) => (
    <span className="block size-8 rounded-full border border-black/15" style={{ background: tono(color) }} />
  );

  return (
    <div>
      <p className="mb-3 text-sm">Color: {producto.color}</p>
      <ul className="flex flex-wrap gap-2">
        {colores.map(({ id, color, stock }) => (
          <li key={id}>
            {id === producto.id ? (
              <span aria-label={`${color}, elegido`} role="img" className="block rounded-full border border-tinta p-1">{circulo(color)}</span>
            ) : stock > 0 ? (
              <Link href={`/producto/${id}`} aria-label={color} title={color} className="block rounded-full border border-transparent p-1 hover:border-gris">{circulo(color)}</Link>
            ) : (
              <span role="img" aria-label={`${color}, sin stock`} title={`${color}: sin stock`} className="relative block cursor-not-allowed p-1 opacity-40 after:absolute after:top-1/2 after:left-0 after:h-px after:w-full after:-rotate-45 after:bg-tinta">
                {circulo(color)}
              </span>
            )}
          </li>
        ))}
      </ul>
    </div>
  );
}
