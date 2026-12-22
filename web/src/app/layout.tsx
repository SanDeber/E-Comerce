import type { Metadata } from "next";
import { Encabezado } from "@/componentes/Encabezado";
import { Pie } from "@/componentes/Pie";
import { tienda } from "@/configuracion/tienda";
import { listarCategorias } from "@/servicios/catalogo";
import "./globals.css";

export const metadata: Metadata = {
  title: { default: tienda.nombre, template: `%s | ${tienda.nombre}` },
  description: tienda.descripcion,
};

export default async function RootLayout({ children }: LayoutProps<"/">) {
  const categorias = await listarCategorias();
  return (
    <html lang="es-AR">
      <body className="flex min-h-dvh flex-col bg-white text-tinta antialiased">
        <Encabezado categorias={categorias} />
        <main className="flex-1">{children}</main>
        <Pie categorias={categorias} />
      </body>
    </html>
  );
}
