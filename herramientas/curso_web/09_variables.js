// Variables: const no cambia, let sí. Evita var.
const nombre = 'Ana';
let edad = 19;
edad = edad + 1;
console.log(nombre, 'tendrá', edad, 'años');

// Tipos de datos
console.log(typeof 'hola', typeof 42, typeof 3.5, typeof true, typeof undefined, typeof null);

// Plantillas de texto con comillas invertidas
const precio = 49.9;
console.log(`El curso cuesta S/ ${precio.toFixed(2)}`);

// Igualdad estricta (===) frente a igualdad con conversión (==)
console.log("'5' == 5  ->", '5' == 5);
console.log("'5' === 5 ->", '5' === 5);

// Conversiones
console.log(Number('12') + 1, String(12) + 1, parseInt('42px'), Number('abc'));
