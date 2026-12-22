import Link from "next/link";
import { tienda } from "@/configuracion/tienda";
import type { Categoria } from "@/tipos/api";

export function Pie({ categorias }: { categorias: Categoria[] }) {
  const { whatsapp, instagram, facebook, email, horario } = tienda.contacto;
  return (
    <footer className="border-t border-linea text-sm">
      <div className="contenedor grid gap-10 py-12 sm:grid-cols-2 lg:grid-cols-4">
        <section id="contacto">
          <h2 className="antetitulo mb-5">Contacto</h2>
          <p className="mb-5 leading-6">
            {horario}. Escribinos por <a href={whatsapp} className="enlace">WhatsApp</a> o a{" "}
            <a href={`mailto:${email}`} className="enlace">{email}</a>.
          </p>
        </section>
        <section>
          <h2 className="antetitulo mb-5">Comprar</h2>
          <ul className="space-y-3">
            {categorias.map(({ id, nombre }) => (
              <li key={id}><Link href={`/catalogo?categoria=${id}`} className="hover:underline">{nombre}</Link></li>
            ))}
          </ul>
        </section>
        <section>
          <h2 className="antetitulo mb-5">Ayuda</h2>
          <ul className="space-y-3">
            <li><Link href="/#preguntas" className="hover:underline">Preguntas frecuentes</Link></li>
            <li><Link href="/terminos" className="hover:underline">Términos y condiciones</Link></li>
          </ul>
        </section>
        <section>
          <h2 className="antetitulo mb-5">Seguinos</h2>
          <ul className="space-y-3">
            <li><a href={instagram} className="hover:underline">Instagram</a></li>
            <li><a href={facebook} className="hover:underline">Facebook</a></li>
          </ul>
        </section>
      </div>
      <div className="border-t border-linea">
        <div className="contenedor flex flex-col items-center gap-3 py-8">
          <p className="text-lg font-medium tracking-[0.12em]">{tienda.nombre}</p>
          <p className="text-center text-gris">Tienda de muestra: los productos, precios e imágenes son de ejemplo.</p>
        </div>
      </div>
    </footer>
  );
}
