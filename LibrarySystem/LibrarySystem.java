package LibrarySystem;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class LibrarySystem
{
    // File where checked-out books will be saved
    private static final String FILENAME = "LibrarySystem.txt";

    public static void main(String[] args)
    {
        Scanner scan = new Scanner(System.in);

        // Load any previously saved books from file
        ArrayList<Book> books = loadBooksFromFile(FILENAME);

        boolean quit = false;

        while (!quit)
        {
            // Display main menu
            System.out.println("\n📚 Welcome to the Library System!");
            System.out.println("1: Check Out a Book");
            System.out.println("2: Return a Book");
            System.out.println("3: View Checked-Out Books");
            System.out.println("4: Exit");
            System.out.print("Enter your choice: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(scan.nextLine());
            } catch (Exception e) {
                System.out.println("❌ Invalid input. Try again.");
                continue;
            }

            switch (choice)
            {
                case 1: // 🔖 Check Out a Book
                    System.out.print("Enter the book title: ");
                    String title = scan.nextLine().trim();

                    System.out.print("Enter the author: ");
                    String author = scan.nextLine().trim();

                    // Check if book is already checked out
                    boolean alreadyCheckedOut = books.stream()
                            .anyMatch(book -> book.getTitle().equalsIgnoreCase(title) &&
                                    book.getAuthor().equalsIgnoreCase(author));

                    if (alreadyCheckedOut)
                        System.out.println("⚠️ Book is already checked out.");
                    else
                    {
                        System.out.print("Would you like to check out this book? (Y/N): ");
                        String confirm = scan.nextLine();

                        if (confirm.equalsIgnoreCase("Y"))
                        {
                            Book newBook = new Book(title, author);
                            books.add(newBook); // Add to list in memory
                            appendBookToFile(newBook, FILENAME); // Add to file
                            System.out.println("✅ Checked out: " + newBook);
                        } else
                            System.out.println("❌ Checkout cancelled.");
                    }
                    break;

                case 2: // 📤 Return a Book
                    if (books.isEmpty())
                    {
                        System.out.println("📭 You have no books to return.");
                        break;
                    }

                    System.out.print("Enter the title of the book to return: ");
                    String returnTitle = scan.nextLine().trim();

                    // Try to remove book from list (case-insensitive)
                    boolean removed = books.removeIf(book ->
                            book.getTitle().equalsIgnoreCase(returnTitle));

                    if (removed)
                    {
                        System.out.println("📤 Returned: " + returnTitle);
                        // Overwrite file with updated book list
                        saveAllBooksToFile(books, FILENAME);
                    } else
                        System.out.println("⚠️ That book is not currently checked out.");
                    break;

                case 3: // 📚 View Checked-Out Books
                    if (books.isEmpty())
                        System.out.println("📭 You have no books checked out.");
                    else
                    {
                        System.out.println("📚 Books currently checked out:");
                        for (Book book : books)
                            System.out.println("- " + book);
                    }
                    break;

                case 4: // 🚪 Exit
                    System.out.println("👋 Exiting... Goodbye!");
                    quit = true;
                    break;

                default:
                    System.out.println("❌ Invalid choice. Enter a number between 1 and 4.");
            }
        }

        scan.close(); // Close scanner to free system resources
    }

    // 🧠 Loads all books from a file at startup
    public static ArrayList<Book> loadBooksFromFile(String filename)
    {
        ArrayList<Book> books = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                // Split line into title and author
                String[] parts = line.split(",", 2);
                if (parts.length == 2)
                    books.add(new Book(parts[0].trim(), parts[1].trim()));
            }
        } catch (FileNotFoundException e)
        {
            System.out.println("📁 No existing book file found. Starting fresh.");
        } catch (IOException e) {
            System.out.println("❌ Error reading file: " + e.getMessage());
        }
        return books;
    }

    // 💾 Appends a single new book to the file (called after successful checkout)
    public static void appendBookToFile(Book book, String filename)
    {
        try (PrintWriter writer = new PrintWriter(new FileOutputStream(filename, true))) {
            writer.println(book.getTitle() + "," + book.getAuthor());
        } catch (IOException e) {
            System.out.println("❌ Error saving book: " + e.getMessage());
        }
    }

    // 💾 Overwrites the file with the current list of books (used after returning a book)
    public static void saveAllBooksToFile(ArrayList<Book> books, String filename)
    {
        try (PrintWriter writer = new PrintWriter(new FileOutputStream(filename)))
        {
            for (Book book : books)
                writer.println(book.getTitle() + "," + book.getAuthor());
        } catch (IOException e) {
            System.out.println("❌ Error writing file: " + e.getMessage());
        }
    }
}