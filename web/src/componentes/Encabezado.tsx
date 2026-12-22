"use client";

import Form from "next/form";
import Link from "next/link";
import { useSelectedLayoutSegment } from "next/navigation";
import { useEffect, useState } from "react";
import { tienda } from "@/configuracion/tienda";
import type { Categoria } from "@/tipos/api";
import { Icono } from "./Iconos";
import { Panel } from "./Panel";

export function Encabezado({ categorias }: { categorias: Categoria[] }) {
  // El inicio abre con una portada: ahí el encabezado arranca transparente.
  const portada = useSelectedLayoutSegment() === null;
  const [bajado, setBajado] = useState(false);
  const { cuentas, favoritos, carrito } = tienda.funciones;

  useEffect(() => {
    const revisar = () => setBajado(window.scrollY > 40);
    revisar();
    window.addEventListener("scroll", revisar, { passive: true });
    return () => window.removeEventListener("scroll", revisar);
  }, []);

  return (
    <header className="encabezado" data-portada={portada || undefined} data-bajado={bajado || undefined}>
      <div className="grid h-full grid-cols-[1fr_auto_1fr] items-center gap-3 px-5 text-sm lg:px-10">
        <div className="flex items-center gap-4 lg:gap-9">
          <Panel
            lado="izquierda"
            titulo="Menú"
            claseBoton="flex items-center gap-2.5 py-2"
            etiqueta="Menú"
            boton={
              <>
                <Icono nombre="menu" />
                <span className="hidden lg:inline">Menú</span>
              </>
            }
          >
            <Menu categorias={categorias} />
          </Panel>
          <Panel
            lado="arriba"
            titulo="Buscar"
            claseBoton="flex items-center gap-4 py-2"
            etiqueta="Buscar"
            boton={
              <>
                <Icono nombre="buscar" />
                <span className="hidden lg:inline">Buscar</span>
              </>
            }
          >
            <Form action="/catalogo" className="mx-auto mt-6 mb-10 flex w-full max-w-2xl items-center gap-4 border-b border-tinta">
              <input
                type="search"
                name="q"
                required
                autoFocus
                aria-label="Qué estás buscando"
                placeholder="¿Qué estás buscando?"
                className="min-w-0 flex-1 bg-transparent py-3 text-xl outline-none placeholder:text-gris"
              />
              <button aria-label="Buscar" className="cursor-pointer p-2">
                <Icono nombre="buscar" />
              </button>
            </Form>
          </Panel>
        </div>

        <Link href="/" className="text-lg font-medium tracking-[0.12em] whitespace-nowrap lg:text-[1.75rem]">
          {tienda.nombre}
        </Link>

        <nav aria-label="Accesos" className="flex items-center justify-end gap-4 lg:gap-7">
          <a href="#contacto" className="hidden lg:inline">
            Contacto
          </a>
          {favoritos && (
            <Link href="/favoritos" aria-label="Favoritos" className="hidden py-2 lg:block">
              <Icono nombre="corazon" />
            </Link>
          )}
          {cuentas && (
            <Link href="/cuenta" aria-label="Mi cuenta" className="py-2">
              <Icono nombre="persona" />
            </Link>
          )}
          {carrito && (
            <Link href="/carrito" aria-label="Carrito" className="py-2">
              <Icono nombre="bolsa" />
            </Link>
          )}
        </nav>
      </div>
    </header>
  );
}

function Menu({ categorias }: { categorias: Categoria[] }) {
  const { cuentas, favoritos } = tienda.funciones;
  return (
    <nav aria-label="Principal" className="mt-9 flex flex-1 flex-col gap-9 pb-6">
      <ul className="space-y-4 text-xl">
        <li><Link href="/catalogo?sexo=MUJER">Mujer</Link></li>
        <li><Link href="/catalogo?sexo=HOMBRE">Hombre</Link></li>
      </ul>
      <ul className="space-y-4 text-xl">
        {categorias.map(({ id, nombre }) => (
          <li key={id}><Link href={`/catalogo?categoria=${id}`}>{nombre}</Link></li>
        ))}
        <li><Link href="/catalogo">Ver todo</Link></li>
      </ul>
      <ul className="mt-auto space-y-3">
        {cuentas && <li><Link href="/cuenta">Mi cuenta</Link></li>}
        {favoritos && <li><Link href="/favoritos">Favoritos</Link></li>}
        <li><a href="#contacto">Contacto</a></li>
      </ul>
    </nav>
  );
}
