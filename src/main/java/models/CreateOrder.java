package models;

import com.google.gson.annotations.SerializedName;

public class CreateOrder {

    @SerializedName("ingredients")
    private String[] ingredients;

    public CreateOrder(String[] ingredients) {
        this.ingredients = ingredients;
    }
}