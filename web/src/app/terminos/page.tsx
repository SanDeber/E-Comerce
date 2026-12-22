import type { Metadata } from "next";

export const metadata: Metadata = { title: "Términos y condiciones" };

export default function PaginaTerminos() {
  return (
    <div className="contenedor min-h-[60vh] max-w-3xl py-16 lg:py-24">
      <h1 className="titulo mb-8 text-center">Términos y condiciones</h1>
      <p className="leading-7 text-gris">
        Acá va el texto legal de la tienda. Lo tiene que redactar o revisar cada local antes de publicar.
      </p>
    </div>
  );
}
