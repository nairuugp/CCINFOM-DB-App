package ui;

import dao.SellerDAO;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextField;
import model.Seller;

public class SellerPanel extends CrudPanel {

    private final SellerDAO dao = new SellerDAO();
    private final JTextField firstName = new JTextField(14);
    private final JTextField lastName = new JTextField(14);
    private final JTextField email = new JTextField(14);
    private final JTextField street = new JTextField(14);
    private final JTextField city = new JTextField(14);
    private final JTextField province = new JTextField(14);
    private final JTextField postalCode = new JTextField(14);
    private final JTextField contact = new JTextField(14);

    public SellerPanel() {
        super(Seller.headers());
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
        for (Seller s : dao.getAll()) {
            rows.add(s.toRow());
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
        contact.setText(cell(row, 8));
    }

    private Seller readForm() {
        Seller s = new Seller();
        s.setFirstName(firstName.getText().trim());
        s.setLastName(lastName.getText().trim());
        s.setEmailAddress(email.getText().trim());
        s.setStreet(street.getText().trim());
        s.setCity(city.getText().trim());
        s.setProvince(province.getText().trim());
        s.setPostalCode(postalCode.getText().trim());
        s.setContactNumber(contact.getText().trim());
        return s;
    }

    @Override
    protected void onAdd() {
        if (!filled(firstName, lastName, email, street, city, province, postalCode, contact)) {
            return;
        }
        Seller s = readForm();
        if (dao.insert(s)) {
            info("Seller added (ID " + s.getSellerId() + ").");
            refresh();
        } else {
            failed("Could not add the seller.");
        }
    }

    @Override
    protected void onUpdate() {
        if (!filled(firstName, lastName, email, street, city, province, postalCode, contact)) {
            return;
        }
        Seller s = readForm();
        s.setSellerId(selectedId());
        if (dao.update(s)) {
            refresh();
        } else {
            failed("Could not update the seller.");
        }
    }

    @Override
    protected void onDelete() {
        if (dao.delete(selectedId())) {
            refresh();
        } else {
            failed("Could not delete the seller.");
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