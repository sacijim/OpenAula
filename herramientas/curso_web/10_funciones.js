// Función declarada
function promedio(a, b) {
  return (a + b) / 2;
}

// Función flecha
const esAprobado = (nota) => nota >= 11;

// Condicionales
function calificar(nota) {
  if (nota >= 18) return 'Excelente';
  if (nota >= 14) return 'Bueno';
  if (esAprobado(nota)) return 'Aprobado';
  return 'Desaprobado';
}

console.log('Promedio:', promedio(14, 17));
for (const nota of [19, 15, 11, 8]) {
  console.log(nota, '->', calificar(nota));
}

// Ciclo for clásico
let tabla = '';
for (let i = 1; i <= 5; i++) {
  tabla += `${i}x3=${i * 3} `;
}
console.log(tabla.trim());
