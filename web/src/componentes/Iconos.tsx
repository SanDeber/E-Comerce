const TRAZOS = {
  menu: "M3 6h18M3 12h18M3 18h18",
  buscar: "M10.5 17a6.5 6.5 0 1 0 0-13 6.5 6.5 0 0 0 0 13ZM15.5 15.5 21 21",
  cerrar: "M5 5l14 14M19 5 5 19",
  corazon:
    "M12 20.5S3 15.4 3 9.2C3 6.3 5.2 4.2 7.7 4.2c1.8 0 3.4 1 4.3 2.7.9-1.7 2.5-2.7 4.3-2.7C18.8 4.2 21 6.3 21 9.2c0 6.2-9 11.3-9 11.3Z",
  persona: "M12 12a4.2 4.2 0 1 0 0-8.4 4.2 4.2 0 0 0 0 8.4ZM4.5 21v-1.5c0-2.8 2.2-4.5 5-4.5h5c2.8 0 5 1.7 5 4.5V21Z",
  bolsa: "M5 8h14l1 13H4L5 8ZM8.5 10V7a3.5 3.5 0 0 1 7 0v3",
  filtros: "M3 7h11M18 7h3M3 17h3M10 17h11M16 4.8v4.4M8 14.8v4.4",
};

export function Icono({ nombre, className = "size-5" }: { nombre: keyof typeof TRAZOS; className?: string }) {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.3" aria-hidden className={className}>
      <path d={TRAZOS[nombre]} />
    </svg>
  );
}
