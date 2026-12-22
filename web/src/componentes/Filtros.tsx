"use client";

import Form from "next/form";
import Link from "next/link";
import type { Categoria } from "@/tipos/api";
import { ORDENES, type Filtros as Valores } from "@/tipos/filtros";
import { tono } from "@/utilidades/formato";
import { Icono } from "./Iconos";
import { Panel } from "./Panel";

interface Props {
  valores: Valores;
  categorias: Categoria[];
  colores: string[];
  talles: string[];
}

export function Filtros({ valores, categorias, colores, talles }: Props) {
  const { q, categoria, sexo, color, talle, orden } = valores;
  const activos = [categoria, sexo, color, talle].filter(Boolean).length;

  return (
    <Panel
      lado="derecha"
      titulo="Filtros"
      claseBoton="flex items-center gap-3 py-2 text-sm"
      boton={<>Filtros{activos > 0 && ` (${activos})`}<Icono nombre="filtros" /></>}
    >
      {/* Al cambiar la búsqueda se arma de nuevo, así muestra siempre lo aplicado. */}
      <Form key={JSON.stringify(valores)} action="/catalogo" className="mt-8 flex flex-1 flex-col gap-8">
        {q && <input type="hidden" name="q" value={q} />}
        <Grupo nombre="orden" titulo="Ordenar por" elegido={orden ?? ""} opciones={Object.entries(ORDENES).map(([valor, texto]) => ({ valor: valor === "novedades" ? "" : valor, texto }))} />
        <Grupo nombre="sexo" titulo="Para" elegido={sexo ?? ""} opciones={[{ valor: "", texto: "Todos" }, { valor: "MUJER", texto: "Mujer" }, { valor: "HOMBRE", texto: "Hombre" }]} />
        <Grupo nombre="categoria" titulo="Categoría" elegido={String(categoria ?? "")} opciones={[{ valor: "", texto: "Todas" }, ...categorias.map((c) => ({ valor: String(c.id), texto: c.nombre }))]} />
        <Grupo nombre="talle" titulo="Talle con stock" elegido={talle ?? ""} opciones={[{ valor: "", texto: "Todos" }, ...talles.map((t) => ({ valor: t, texto: t }))]} />
        <Grupo nombre="color" titulo="Color" elegido={color ?? ""} opciones={[{ valor: "", texto: "Todos" }, ...colores.map((c) => ({ valor: c, texto: c, muestra: tono(c) }))]} />
        <div className="sticky bottom-0 -mx-6 mt-auto flex gap-3 border-t border-linea bg-white px-6 py-4 lg:-mx-12 lg:px-12">
          <Link href={q ? `/catalogo?q=${encodeURIComponent(q)}` : "/catalogo"} className="boton flex-1">Limpiar</Link>
          <button className="boton boton-lleno flex-1">Aplicar</button>
        </div>
      </Form>
    </Panel>
  );
}

interface GrupoProps {
  nombre: string;
  titulo: string;
  elegido: string;
  opciones: { valor: string; texto: string; muestra?: string }[];
}

function Grupo({ nombre, titulo, elegido, opciones }: GrupoProps) {
  return (
    <fieldset>
      <legend className="antetitulo mb-3">{titulo}</legend>
      <div className="flex flex-wrap gap-2 text-sm">
        {opciones.map(({ valor, texto, muestra }) => (
          <label key={valor} className="flex min-h-10 cursor-pointer items-center gap-2 border border-linea px-3.5 transition-colors hover:border-tinta has-checked:border-tinta has-checked:shadow-[inset_0_0_0_1px_var(--color-tinta)] has-focus-visible:outline-2">
            <input type="radio" name={nombre} value={valor} defaultChecked={valor === elegido} className="sr-only" />
            {muestra && <span className="size-3.5 rounded-full border border-black/15" style={{ background: muestra }} />}
            {texto}
          </label>
        ))}
      </div>
    </fieldset>
  );
}
