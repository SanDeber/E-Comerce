import type { Metadata } from "next";
import { EnPreparacion } from "@/componentes/EnPreparacion";

export const metadata: Metadata = { title: "Favoritos" };

export default function PaginaFavoritos() {
  return <EnPreparacion titulo="Favoritos" />;
}
