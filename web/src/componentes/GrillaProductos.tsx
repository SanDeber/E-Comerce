import Image from "next/image";
import Link from "next/link";
import type { Producto } from "@/tipos/api";
import { precio } from "@/utilidades/formato";

export function GrillaProductos({ productos }: { productos: Producto[] }) {
  return (
    <ul className="grid grid-cols-2 gap-x-2 gap-y-8 lg:grid-cols-4 lg:gap-x-4 lg:gap-y-12">
      {productos.map((producto) => (
        <li key={producto.id}><TarjetaProducto producto={producto} /></li>
      ))}
    </ul>
  );
}

function TarjetaProducto({ producto }: { producto: Producto }) {
  const { id, nombre, color, imagenes, stock, variantes } = producto;
  const medidas = "(min-width: 64rem) 25vw, 50vw";
  const colores = variantes.length + 1;
  return (
    <Link href={`/producto/${id}`} className="group block">
      <div className="relative aspect-4/5 overflow-hidden bg-papel">
        <Image src={imagenes[0].url} alt={`${nombre}, ${color}`} fill sizes={medidas} className={`object-cover ${stock ? "" : "opacity-55"}`} />
        {/* Al pasar el mouse se ve la segunda foto. */}
        {imagenes[1] && stock > 0 && (
          <Image src={imagenes[1].url} alt="" fill sizes={medidas} className="object-cover opacity-0 transition-opacity duration-500 group-hover:opacity-100" />
        )}
        {stock === 0 && <span className="absolute top-3 left-3 bg-white px-2.5 py-1 text-xs">Sin stock</span>}
      </div>
      <div className="px-1 pt-3 text-sm leading-5 lg:px-2">
        <h3>{nombre}</h3>
        <p className="text-gris">{precio(producto.precio)}</p>
        <p className="mt-1 text-xs text-gris">{colores > 1 ? `${color}, ${colores} colores` : color}</p>
      </div>
    </Link>
  );
}
