import Link from "next/link";

export default function NoEncontrado() {
  return (
    <div className="flex min-h-[60vh] flex-col items-center justify-center px-5 py-20 text-center">
      <h1 className="titulo mb-3">No encontramos esta página</h1>
      <p className="mb-9 text-gris">Puede que el producto ya no esté disponible.</p>
      <Link href="/catalogo" className="boton">Ver el catálogo</Link>
    </div>
  );
}
