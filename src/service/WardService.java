package service;

import dao.WardDAO;
import java.util.List;
import model.Ward;

public class WardService {
    private WardDAO wardDAO;

    public WardService() {
        this.wardDAO = new WardDAO();
    }

    public void addWard(Ward ward) { wardDAO.addWard(ward); }
    public void updateWard(Ward ward) { wardDAO.updateWard(ward); }
    public void deleteWard(int id) { wardDAO.deleteWard(id); }
    public List<Ward> getAllWards() { return wardDAO.getAllWards(); }
}
