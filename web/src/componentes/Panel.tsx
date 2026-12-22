"use client";

import { useRef, type ReactNode } from "react";
import { Icono } from "./Iconos";

interface Props {
  lado: "izquierda" | "derecha" | "arriba";
  titulo: string;
  /** Contenido del botón que lo abre. */
  boton: ReactNode;
  /** Nombre del botón cuando su texto no se ve. */
  etiqueta?: string;
  claseBoton?: string;
  children: ReactNode;
}

/** Panel deslizable. Se cierra con Escape, al tocar afuera, al elegir un enlace o al enviar un formulario. */
export function Panel({ lado, titulo, boton, etiqueta, claseBoton, children }: Props) {
  const panel = useRef<HTMLDialogElement>(null);
  const cerrar = () => panel.current?.close();

  return (
    <>
      <button
        type="button"
        aria-label={etiqueta}
        aria-haspopup="dialog"
        className={`cursor-pointer ${claseBoton ?? ""}`}
        onClick={() => panel.current?.showModal()}
      >
        {boton}
      </button>
      <dialog
        ref={panel}
        aria-label={titulo}
        className={`panel panel-${lado} overscroll-contain`}
        onClick={(e) => {
          const destino = e.target as HTMLElement;
          if (destino === panel.current || destino.closest("a")) cerrar();
        }}
        onSubmit={cerrar}
      >
        <div className="flex h-full flex-col px-6 py-6 lg:px-12 lg:py-8">
          <button type="button" onClick={cerrar} className="flex cursor-pointer items-center gap-4 self-start py-1 text-sm">
            <Icono nombre="cerrar" />
            Cerrar
          </button>
          {children}
        </div>
      </dialog>
    </>
  );
}
