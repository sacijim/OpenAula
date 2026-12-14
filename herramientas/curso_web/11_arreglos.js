const notas = [14, 18, 9, 16, 11];

// Métodos que recorren el arreglo sin escribir el ciclo
console.log('Aprobadas:', notas.filter((n) => n >= 11));
console.log('Con 1 punto extra:', notas.map((n) => Math.min(n + 1, 20)));
console.log('Suma:', notas.reduce((total, n) => total + n, 0));
console.log('¿Alguna 20?', notas.some((n) => n === 20));
console.log('Ordenadas:', [...notas].sort((a, b) => a - b));

// Objetos: datos con nombre
const alumno = { nombre: 'Luis', nota: 15, cursos: ['HTML', 'CSS'] };
alumno.cursos.push('JavaScript');
const { nombre, nota } = alumno;   // desestructuración
console.log(`${nombre} tiene ${nota} y lleva ${alumno.cursos.length} cursos`);

// Arreglo de objetos
const alumnos = [
  { nombre: 'Ana', nota: 17 },
  { nombre: 'Luis', nota: 9 },
  { nombre: 'Rosa', nota: 14 },
];
const mejor = alumnos.reduce((a, b) => (b.nota > a.nota ? b : a));
console.log('Mejor nota:', mejor.nombre);

// JSON: el formato para enviar datos entre programas
const texto = JSON.stringify(alumnos[0]);
console.log(texto, '->', JSON.parse(texto).nombre);
