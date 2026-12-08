package ui;

import dao.CustomerDAO;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextField;
import model.Customer;

public class CustomerPanel extends CrudPanel {

    private final CustomerDAO dao = new CustomerDAO();
    private final JTextField firstName = new JTextField(14);
    private final JTextField lastName = new JTextField(14);
    private final JTextField email = new JTextField(14);
    private final JTextField street = new JTextField(14);
    private final JTextField city = new JTextField(14);
    private final JTextField province = new JTextField(14);
    private final JTextField postalCode = new JTextField(14);
    private final JTextField contact = new JTextField(14);

    public CustomerPanel() {
        super(Customer.headers());
        addField("First name", firstName);
        addField("Last name", lastName);
        addField("Email", email);
        addField("Street", street);
        addField("City", city);
        addField("Province", province);
        addField("Postal code", postalCode);
        addField("Contact number", contact);
        refresh();
    }

    @Override
    public void refresh() {
        List<String[]> rows = new ArrayList<>();
        for (Customer c : dao.getAll()) {
            rows.add(c.toRow());
        }
        setRows(rows);
    }

    @Override
    protected void onRowSelected(int row) {
        firstName.setText(cell(row, 1));
        lastName.setText(cell(row, 2));
        email.setText(cell(row, 3));
        street.setText(cell(row, 4));
        city.setText(cell(row, 5));
        province.setText(cell(row, 6));
        postalCode.setText(cell(row, 7));
        contact.setText(cell(row, 9));   // column 8 is "Registered"
    }

    private Customer readForm() {
        Customer c = new Customer();
        c.setFirstName(firstName.getText().trim());
        c.setLastName(lastName.getText().trim());
        c.setEmailAddress(email.getText().trim());
        c.setStreet(street.getText().trim());
        c.setCity(city.getText().trim());
        c.setProvince(province.getText().trim());
        c.setPostalCode(postalCode.getText().trim());
        c.setContactNumber(contact.getText().trim());
        c.setDateRegistered(LocalDate.now());
        return c;
    }

    @Override
    protected void onAdd() {
        if (!filled(firstName, lastName, email, street, city, province, postalCode, contact)) {
            return;
        }
        Customer c = readForm();
        if (dao.insert(c)) {
            info("Customer added (ID " + c.getCustomerId() + ").");
            refresh();
        } else {
            failed("Could not add the customer.");
        }
    }

    @Override
    protected void onUpdate() {
        if (!filled(firstName, lastName, email, street, city, province, postalCode, contact)) {
            return;
        }
        Customer c = readForm();
        c.setCustomerId(selectedId());
        if (dao.update(c)) {
            refresh();
        } else {
            failed("Could not update the customer.");
        }
    }

    @Override
    protected void onDelete() {
        if (dao.delete(selectedId())) {
            refresh();
        } else {
            failed("Could not delete the customer.");
        }
    }

    @Override
    protected void clearForm() {
        firstName.setText("");
        lastName.setText("");
        email.setText("");
        street.setText("");
        city.setText("");
        province.setText("");
        postalCode.setText("");
        contact.setText("");
    }
}