import { PREGUNTAS } from "@/datos/preguntas";

export function Preguntas() {
  return (
    <section id="preguntas" className="contenedor max-w-3xl py-16 lg:py-24">
      <h2 className="titulo mb-8 text-center">Preguntas frecuentes</h2>
      <div className="border-t border-linea">
        {PREGUNTAS.map(({ pregunta, respuesta }) => (
          <Desplegable key={pregunta} titulo={pregunta}>{respuesta}</Desplegable>
        ))}
      </div>
    </section>
  );
}

export function Desplegable({ titulo, abierto, children }: { titulo: string; abierto?: boolean; children: React.ReactNode }) {
  return (
    <details open={abierto} className="group border-b border-linea">
      <summary className="flex cursor-pointer list-none items-center justify-between gap-6 py-5 [&::-webkit-details-marker]:hidden">
        {titulo}
        <span aria-hidden className="text-xl leading-none font-light transition-transform group-open:rotate-45">+</span>
      </summary>
      <div className="pr-10 pb-6 leading-7 text-gris">{children}</div>
    </details>
  );
}
