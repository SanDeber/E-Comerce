"use client";

import { useState } from "react";
import { tienda } from "@/configuracion/tienda";
import type { Producto } from "@/tipos/api";

/** Talles, stock y botón de compra. Sin stock, el botón queda deshabilitado. */
export function CompraProducto({ producto }: { producto: Producto }) {
  const { talles, stock, nombre, color } = producto;
  const [talle, setTalle] = useState<string>();
  const [aviso, setAviso] = useState("");

  const disponibles = talles.length ? talles.find((t) => t.talle === talle)?.stock : stock;
  const faltaTalle = talles.length > 0 && !talle;

  function agregar() {
    // El carrito es una tarea aparte (KAN-5): por ahora solo avisa.
    setAviso(faltaTalle ? "Elegí un talle para continuar." : "El carrito todavía no está disponible.");
  }

  const consulta = `Hola, quiero consultar por: ${nombre}, ${color}${talle ? `, talle ${talle}` : ""}`;

  return (
    <div className="space-y-6">
      {talles.length > 0 && (
        <fieldset>
          <legend className="mb-3 text-sm">Talle</legend>
          <div className="grid grid-cols-4 gap-2">
            {talles.map((t) => (
              <label
                key={t.talle}
                className="flex min-h-12 cursor-pointer items-center justify-center border border-linea transition-colors hover:border-tinta has-checked:border-tinta has-checked:shadow-[inset_0_0_0_1px_var(--color-tinta)] has-disabled:cursor-not-allowed has-disabled:border-linea has-disabled:bg-papel has-disabled:text-gris has-disabled:line-through has-focus-visible:outline-2"
              >
                <input
                  type="radio"
                  name="talle"
                  value={t.talle}
                  disabled={t.stock === 0}
                  checked={t.talle === talle}
                  onChange={() => {
                    setTalle(t.talle);
                    setAviso("");
                  }}
                  className="sr-only"
                />
                {t.talle}
              </label>
            ))}
          </div>
        </fieldset>
      )}

      <p className="text-sm text-gris" aria-live="polite">
        {stock === 0
          ? "Sin stock en este color."
          : disponibles === undefined
            ? "Elegí un talle para ver el stock."
            : disponibles === 1
              ? "Queda 1 unidad."
              : `${disponibles} unidades en stock.`}
      </p>

      {tienda.funciones.carrito ? (
        <button type="button" disabled={stock === 0} onClick={agregar} className="boton boton-lleno w-full">
          {stock === 0 ? "Sin stock" : "Agregar al carrito"}
        </button>
      ) : (
        <a href={`${tienda.contacto.whatsapp}?text=${encodeURIComponent(consulta)}`} className="boton boton-lleno w-full">
          Consultar por WhatsApp
        </a>
      )}
      <p role="status" className="text-sm empty:hidden">{aviso}</p>
    </div>
  );
}
