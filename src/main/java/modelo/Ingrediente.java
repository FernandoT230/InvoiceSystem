package modelo;

public class Ingrediente {
    private String nomIngrediente;
    private double stockDisponible;

    public Ingrediente(String nomIngrediente, double stockDisponible) {
        this.nomIngrediente = nomIngrediente;
        this.stockDisponible = stockDisponible;
    }

    public String getNomIngrediente() {
        return nomIngrediente;
    }

    public void setNomIngrediente(String nomIngrediente) {
        this.nomIngrediente = nomIngrediente;
    }

    public double getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(double stockDisponible) {
        this.stockDisponible = stockDisponible;
    }
}

