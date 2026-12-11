package domain;

import java.util.Arrays;
import java.util.List;

public enum Subcategoria {
    ROPA("Ropa", Categoria.HOMBRE, Categoria.MUJER, Categoria.NINOS),
    CALZADO("Calzado", Categoria.HOMBRE, Categoria.MUJER, Categoria.NINOS),
    ACCESORIOS("Accesorios", Categoria.HOMBRE, Categoria.MUJER),
    VAQUEROS("Vaqueros", Categoria.HOMBRE, Categoria.MUJER),
    CAMISETAS("Camisetas y camisas", Categoria.HOMBRE, Categoria.MUJER),
    ABRIGOS("Abrigos y chaquetas", Categoria.HOMBRE, Categoria.MUJER),
    VESTIDOS("Vestidos", Categoria.MUJER),
    BOLSOS("Bolsos", Categoria.MUJER),
    MOVILES("Móviles y tablets", Categoria.ELECTRONICA),
    CONSOLAS("Consolas y videojuegos", Categoria.ELECTRONICA),
    AUDIO("Auriculares y audio", Categoria.ELECTRONICA),
    DECORACION("Decoración", Categoria.HOGAR),
    JUGUETES("Juguetes", Categoria.NINOS);

    private final String nombreVisible;
    private final List<Categoria> categoriasPadre;

    Subcategoria(String nombreVisible, Categoria... categoriasPadre) {
        this.nombreVisible = nombreVisible;
        this.categoriasPadre = Arrays.asList(categoriasPadre);
    }

    public boolean perteneceACategoria(Categoria cat) {
        return categoriasPadre.contains(cat);
    }

    public Categoria getCategoriaPadre() {
        return categoriasPadre.get(0);
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}