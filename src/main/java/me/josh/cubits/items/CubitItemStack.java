package me.josh.cubits.items;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitDatabase;

import java.io.*;

public class CubitItemStack implements Serializable {

    private static final long serialVersionUID = 3;
    private transient ItemBase itemBase;
    private  int amount;

    public CubitItemStack(ItemBase itemBase, int amount){
        this.itemBase = itemBase;
        this.amount = amount;
    }

    // Serialization Methods
    @Serial
    private void readObject(ObjectInputStream in)
            throws IOException, ClassNotFoundException {
        in.defaultReadObject();

        String identifier = in.readUTF();
        itemBase = CubitDatabase.getAllItem(identifier);

        if (itemBase == null) {
            Main.getInstance().getLogger().warning(
                    "Unknown saved item '" + identifier + "'. Removing that stack."
            );

            amount = 0;
        }
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeUTF(itemBase == null ? "" : itemBase.getIdentifier());
    }

    public ItemBase getItemBase() {
        return itemBase;
    }

    public void setItemBase(ItemBase itemBase) {
        this.itemBase = itemBase;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
