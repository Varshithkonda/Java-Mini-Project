import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Scanner;

public class ShoppingCart{
    public static void main(String[] args) throws Exception{
        Scanner sc = new Scanner(System.in);
        // products stroed in an Array
        String[] products = {
            "Laptop", "Mobile", "Headphones", "Keyboard", "Mouse", "Television", "Refrigirator", "Home Theater"
            };
        // Cost for each product
        int[] cost = {
            100000,50000,8000,3000,5000,150000,30000,25000
        };
        // to store cart elements
        ArrayList<String> cart = new ArrayList<>();
        LinkedList<String> history = new LinkedList<>();
        int in = 0;
        while(in != 6){
        System.out.println("\n1.Add to your cart.\n2.View cart.\n3.Remove Product\n4.Calculate cost.\n5.Deleted items.\n6.Exit.");
        System.out.println("Enter your choice: ");
        in = sc.nextInt();
        sc.nextLine();
        switch (in){
            case 1:
                System.out.println("Enter the name of the product: ");
                String productin = sc.nextLine();

                try {
                    boolean found = false;

                    for (String product : products) {
                        if (product.equalsIgnoreCase(productin)) {
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        throw new Exception("Sorry, Out of stock");
                    }

                    System.out.println("Product added to cart: " + productin);
                    cart.add(productin);

                } 
                catch (Exception e) {
                    System.out.println(e.getMessage());
                    break;
                }
                break;
            case 2:
                System.out.println("Cart:" + cart);
                break;
            case 3:
                String re = sc.nextLine();
                System.out.println(cart.remove(re));
                history.add(re);
                break;
            case 4:
                double totalCost = 0;

                for (String cartItem : cart) {

                    for (int i = 0; i < products.length; i++) {
                        if (products[i].equalsIgnoreCase(cartItem)) {
                            totalCost += cost[i];
                            break;
                        }
                    }
                }
                System.out.println("inital cost: " + totalCost);
                if(cart.size()>=5){
                    double dis = totalCost*.10;
                    double disc = totalCost-dis;
                    System.out.println("Discount: " + dis);
                    System.out.println("Total cost: " + disc);
                }
                System.out.println();
                break;
            case 5:
                System.out.println("History: " + history);
                break;
            case 6:
                System.out.println("Thankyou for shopping with us....");
                break;
            default:
                System.out.println("Enter correct choice.");
            }
        }
    }
}