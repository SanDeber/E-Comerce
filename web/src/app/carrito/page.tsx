import type { Metadata } from "next";
import { EnPreparacion } from "@/componentes/EnPreparacion";

export const metadata: Metadata = { title: "Carrito" };

export default function PaginaCarrito() {
  return <EnPreparacion titulo="Carrito" />;
}
