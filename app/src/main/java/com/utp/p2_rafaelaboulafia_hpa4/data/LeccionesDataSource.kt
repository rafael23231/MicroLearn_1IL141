package com.utp.p2_rafaelaboulafia_hpa4.data

import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion

object LeccionesDataSource {

    fun getLecciones(): List<Leccion> = listOf(
        Leccion(
            id = 1,
            titulo = "¿Qué es la Gravedad?",
            categoria = "Ciencia",
            contenido = "La gravedad es una fuerza natural que atrae a los objetos con masa entre sí. " +
                    "Es la razón por la que tus pies permanecen en el suelo y por la que los planetas " +
                    "orbitan alrededor de las estrellas. Isaac Newton describió esta fuerza en 1687, " +
                    "y Albert Einstein la redefinió como la curvatura del espacio-tiempo.",
            imagenUrl = ""
        ),
        Leccion(
            id = 2,
            titulo = "¿Cómo funciona Internet?",
            categoria = "Tecnología",
            contenido = "Internet es una red global de computadoras interconectadas que se comunican " +
                    "mediante el protocolo TCP/IP. Los datos viajan en paquetes por cables de fibra " +
                    "óptica y satélites. Un router dirige cada paquete hacia su destino, " +
                    "permitiendo que millones de dispositivos se comuniquen simultáneamente.",
            imagenUrl = ""
        ),
        Leccion(
            id = 3,
            titulo = "La Caída del Imperio Romano",
            categoria = "Historia",
            contenido = "El Imperio Romano de Occidente cayó en el año 476 d.C. cuando el jefe " +
                    "bárbaro Odoacro depuso al último emperador, Rómulo Augústulo. Entre las causas " +
                    "se encuentran las invasiones bárbaras, la crisis económica, la corrupción " +
                    "política y la división del Imperio en el año 395 d.C.",
            imagenUrl = ""
        ),
        Leccion(
            id = 4,
            titulo = "¿Qué es el ADN?",
            categoria = "Ciencia",
            contenido = "El ADN (ácido desoxirribonucleico) es la molécula que contiene la información " +
                    "genética de todos los seres vivos. Tiene forma de doble hélice y está compuesto " +
                    "por cuatro bases: adenina, timina, guanina y citosina. Cada célula humana " +
                    "contiene aproximadamente 3 metros de ADN enrollado.",
            imagenUrl = ""
        ),
        Leccion(
            id = 5,
            titulo = "Inteligencia Artificial",
            categoria = "Tecnología",
            contenido = "La inteligencia artificial (IA) es la simulación de procesos de inteligencia " +
                    "humana por parte de sistemas informáticos. Incluye el aprendizaje automático, " +
                    "el procesamiento del lenguaje natural y la visión por computadora. " +
                    "Hoy se usa en medicina, transporte, educación y entretenimiento.",
            imagenUrl = ""
        ),
        Leccion(
            id = 6,
            titulo = "El Teorema de Pitágoras",
            categoria = "Matemáticas",
            contenido = "El teorema de Pitágoras establece que en un triángulo rectángulo, " +
                    "el cuadrado de la hipotenusa es igual a la suma de los cuadrados de los catetos: " +
                    "a² + b² = c². Este teorema fue demostrado por el matemático griego Pitágoras " +
                    "en el siglo VI a.C. y es fundamental en geometría y trigonometría.",
            imagenUrl = ""
        ),
        Leccion(
            id = 7,
            titulo = "El Renacimiento",
            categoria = "Historia",
            contenido = "El Renacimiento fue un movimiento cultural y artístico que surgió en Italia " +
                    "entre los siglos XIV y XVI. Representó un redescubrimiento de la cultura " +
                    "grecorromana y el inicio del humanismo. Figuras como Leonardo da Vinci, " +
                    "Miguel Ángel y Rafael definieron este período de grandes avances en arte y ciencia.",
            imagenUrl = ""
        ),
        Leccion(
            id = 8,
            titulo = "¿Qué son los Agujeros Negros?",
            categoria = "Ciencia",
            contenido = "Un agujero negro es una región del espacio donde la gravedad es tan intensa " +
                    "que nada, ni siquiera la luz, puede escapar de ella. Se forman cuando una " +
                    "estrella masiva colapsa al final de su vida. El límite de no retorno se llama " +
                    "horizonte de eventos. En 2019 se capturó la primera imagen de uno.",
            imagenUrl = ""
        ),
        Leccion(
            id = 9,
            titulo = "Programación Orientada a Objetos",
            categoria = "Tecnología",
            contenido = "La programación orientada a objetos (POO) es un paradigma que organiza el " +
                    "software en objetos que combinan datos y comportamiento. Sus cuatro pilares son: " +
                    "encapsulamiento, herencia, polimorfismo y abstracción. Lenguajes como Java, " +
                    "Kotlin y Python siguen este paradigma.",
            imagenUrl = ""
        ),
        Leccion(
            id = 10,
            titulo = "El Sistema Solar",
            categoria = "Ciencia",
            contenido = "El Sistema Solar está formado por el Sol y todos los cuerpos celestes que " +
                    "orbitan a su alrededor: 8 planetas, lunas, asteroides y cometas. Los planetas " +
                    "en orden son: Mercurio, Venus, Tierra, Marte, Júpiter, Saturno, Urano y Neptuno. " +
                    "Tiene aproximadamente 4.600 millones de años de antigüedad.",
            imagenUrl = ""
        ),
        Leccion(
            id = 11,
            titulo = "La Revolución Industrial",
            categoria = "Historia",
            contenido = "La Revolución Industrial comenzó en Gran Bretaña a mediados del siglo XVIII " +
                    "y transformó la producción manual en producción mecanizada. La invención de la " +
                    "máquina de vapor por James Watt fue clave en este proceso. Cambió radicalmente " +
                    "la sociedad, la economía y las condiciones de vida de millones de personas.",
            imagenUrl = ""
        ),
        Leccion(
            id = 12,
            titulo = "¿Qué es el Machine Learning?",
            categoria = "Tecnología",
            contenido = "El Machine Learning es una rama de la IA que permite a las máquinas aprender " +
                    "de los datos sin ser programadas explícitamente. Los algoritmos identifican " +
                    "patrones y mejoran su rendimiento con la experiencia. Se usa en recomendaciones " +
                    "de Netflix, detección de spam y diagnósticos médicos.",
            imagenUrl = ""
        )
    )
}
