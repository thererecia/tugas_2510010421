package tugas_2510010421;

public class Praktek1PBO2 {

    public static void main(String[] args) {
        dbCRUD crud = new dbCRUD();

        crud.CetakKategori();
        System.out.println();

        crud.CetakProduk();
        System.out.println();

        crud.CetakAdmin();
        System.out.println();

        crud.CetakMember();
        System.out.println();

        crud.CetakOrders();
        System.out.println();

        java.awt.EventQueue.invokeLater(() -> new tesFrame().setVisible(true));
    }
}