import Link from "next/link";

/** Para las secciones que ya tienen su lugar en la tienda pero todavía no están hechas. */
export function EnPreparacion({ titulo }: { titulo: string }) {
  return (
    <div className="flex min-h-[60vh] flex-col items-center justify-center px-5 py-20 text-center">
      <h1 className="titulo mb-3">{titulo}</h1>
      <p className="mb-9 text-gris">Esta sección todavía no está disponible.</p>
      <Link href="/catalogo" className="boton">Ver el catálogo</Link>
    </div>
  );
}
