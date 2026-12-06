import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Exercise (Chapter 4: GUIs with Swing) — matching a layout.
 *
 * Press ▶ on {@code main} to open the window. The two labelled text fields
 * are stacked vertically, with the "Submit" and "Cancel" buttons centred in
 * a row beneath them.
 *
 * There is no automated test for this exercise: you check it by running it and
 * comparing with the picture. See "4.5 Testing UI code" for why UI layout is
 * usually verified by eye rather than by a test.
 *
 * Relevant reading: 4.1 Creating and showing a window, 4.2 Java Swing visual
 * components.
 */
public class RegistrationForm {

  /**
   * Builds the form with its two field rows and its button row.
   *
   * @return the form's root panel
   */
  public static JPanel buildForm() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    panel.add(nameRow("First name:"));
    panel.add(nameRow("Last name:"));

    JPanel buttons = new JPanel();
    buttons.add(new JButton("Submit"));
    buttons.add(new JButton("Cancel"));
    panel.add(buttons);
    return panel;
  }

  private static JPanel nameRow(String labelText) {
    JPanel row = new JPanel();
    JLabel label = new JLabel(labelText);
    JTextField field = new JTextField(12);
    label.setLabelFor(field);
    row.add(label);
    row.add(field);
    return row;
  }

  /** Shows the form in a window so you can compare it with the target picture. */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          JFrame frame = new JFrame("Registration");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.setContentPane(buildForm());
          frame.pack();
          frame.setVisible(true);
        });
  }
}
