#!/usr/bin/env python3
"""Pasa a C# el dibujo de la app de Android (Java puro), para que el móvil y el PC compartan los mismos paisajes.
Uso: python3 pasa.py carpeta_java carpeta_salida"""
import re, sys, pathlib

FICHEROS = ["Escena", "Cuadro", "Dibujo", "Tema", "Astro", "Catalan"]


def anidadas(s):
    """{{1, 2}, {3}} en una matriz de matrices: C# pide el tipo de cada fila."""
    sal, i = [], 0
    for m in iter(lambda: re.compile(r"\b(int|float|double)\[\]\[\](?: \w+ = |)\{").search(s, i), None):
        sal.append(s[i:m.end()])
        i, hondo = m.end(), 1
        while hondo:
            c = s[i]
            if c == "{":
                hondo += 1
                sal.append("new " + m[1] + "[] ")
            elif c == "}":
                hondo -= 1
            sal.append(c)
            i += 1
    return "".join(sal) + s[i:]


def pasa(nombre, s):
    s = re.sub(r"^(package|import) .*\n", "", s, flags=re.M)
    # Las cifras van en tres niveles: eso C# lo entiende con corchetes
    s = re.sub(r"(\[\]\[\]\[\] \w+ = )(\{.*?\n    \});", lambda m: m[1] + m[2].replace("{", "[").replace("}", "]") + ";", s, flags=re.S)
    s = anidadas(s)
    s = re.sub(r"(\w+)\[\]\[\] (\w+) = \{", r"\1[][] \2 = new \1[][] {", s)
    s = s.replace("java.util.", "")
    s = s.replace("@Override ", "")
    s = re.sub(r"\bstatic synchronized\b", "static", s)
    s = re.sub(r"\bstatic final class\b", "sealed class", s)
    s = re.sub(r"\bfinal class\b", "sealed class", s)
    s = re.sub(r"\bstatic final (int|float|long|double) (?=\w+ =)", r"const \1 ", s)
    s = re.sub(r"\bfinal ", "readonly ", s)
    s = re.sub(r"\bboolean\b", "bool", s)
    s = re.sub(r"\bbyte\b", "sbyte", s)
    s = re.sub(r"\bString\.\.\. ", "params string[] ", s)
    s = re.sub(r"\bString\b", "string", s)
    s = re.sub(r"for \((\w+(?:\[\])*) (\w+) : ", r"foreach (\1 \2 in ", s)
    s = re.sub(r"\.length\(\)|\.length\b", ".Length", s)
    s = re.sub(r"\.charAt\((\w+)\)", r"[\1]", s)
    s = s.replace(".replace(", ".Replace(").replace(".isEmpty()", ".Length == 0")
    s = s.replace("0xff000000", "(-16777216)")     # allí sin signo
    s = re.sub(r"\bbase\b", "@base", s)
    # En C# un campo y un método no pueden llamarse igual
    s = re.sub(r"\b(pal|rampas|franja)\(", r"\1De(", s)
    s = re.sub(r"\) \{ this\(", ") : this(", s)
    s = re.sub(r"(Escena\(int w, int h, Estado e\)) : this\((.*?)\); \}", r"\1 : this(\2) { }", s)
    # Lo que en Java es del paquete, aquí es de la aplicación
    s = re.sub(r"^( {4}|class )(?=(?:static |const |readonly |sealed )*[\w\[\]]+(?:\[\])* \w+[ (;,=])(?!return|else|case|public|private|internal)", r"\1internal ", s, flags=re.M)
    s = s.replace("        bool suena()", "        internal bool suena()")
    s = re.sub(r"^(public )?sealed class", "public sealed class", s, flags=re.M)
    return "// Generado por pasa.py a partir de %s.java: no lo cambies aquí.\nnamespace OrillaPlus;\n\n%s" % (nombre, s.strip() + "\n")


def catalan(s):
    s = "".join('        ["%s"] = "%s",\n' % x for x in re.findall(r'^ +p\("((?:[^"\\]|\\.)*)", "((?:[^"\\]|\\.)*)"\);', s, re.M))
    return "// Generado por pasa.py a partir de Catalan.java: no lo cambies aquí.\nnamespace OrillaPlus;\n\nstatic class Catalan\n{\n    internal static readonly Dictionary<string, string> T = new()\n    {\n%s    };\n}\n" % s


de, a = map(pathlib.Path, sys.argv[1:3])
a.mkdir(parents=True, exist_ok=True)
for f in FICHEROS:
    s = (de / (f + ".java")).read_text("utf-8")
    (a / (f + ".cs")).write_text(catalan(s) if f == "Catalan" else pasa(f, s), "utf-8")
