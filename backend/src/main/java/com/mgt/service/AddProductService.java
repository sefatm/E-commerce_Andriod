package com.mgt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgt.dao.AddProductDAO;
import com.mgt.dao.OfferDAO;
import com.mgt.model.AddProduct;

@Service
public class AddProductService {

	@Autowired
	AddProductDAO addProductDAO;

	@Autowired
	OfferDAO offerDAO;

	@Autowired
	NotificationService notificationService;
	
	public void create(AddProduct product) {
		product.setApprovalStatus(normalizeApprovalStatus(product.getApprovalStatus(), "PENDING"));
		addProductDAO.save(product);
		notificationService.admin(
				"New product waiting approval",
				safe(product.getName(), "A seller product") + " was submitted for approval.",
				"PRODUCT_PENDING",
				"warn",
				"/admin/products/approvals",
				"PRODUCT",
				(long) product.getId()
		);
	}

	public List<AddProduct> getall() {
		return addProductDAO.getAll();
	}

	public List<AddProduct> getPublicProducts() {
		return addProductDAO.getPublicProducts();
	}

	public List<AddProduct> getPendingProducts() {
		return addProductDAO.getByApprovalStatus("PENDING");
	}

	public List<AddProduct> getRejectedProducts() {
		return addProductDAO.getByApprovalStatus("REJECTED");
	}

	public boolean approve(int id) {
		AddProduct product = addProductDAO.getById(id);
		if (product == null) return false;
		product.setApprovalStatus("APPROVED");
		product.setRejectionReason(null);
		addProductDAO.update(product);
		notifySeller(product, "Product approved",
				safe(product.getName(), "Your product") + " is now visible in the store.",
				"PRODUCT_APPROVED", "success");
		return true;
	}

	public boolean reject(int id, String reason) {
		AddProduct product = addProductDAO.getById(id);
		if (product == null) return false;
		product.setApprovalStatus("REJECTED");
		product.setRejectionReason(reason);
		addProductDAO.update(product);
		notifySeller(product, "Product rejected",
				safe(reason, safe(product.getName(), "Your product") + " needs correction."),
				"PRODUCT_REJECTED", "warn");
		return true;
	}

	public void update(AddProduct product) {
		product.setApprovalStatus(normalizeApprovalStatus(product.getApprovalStatus(), "PENDING"));
		addProductDAO.update(product);
	}

	public void delete(int id) {
		offerDAO.detachProduct(id);

		addProductDAO.delete(id);
	}

	public AddProduct getById(int id) {
        return addProductDAO.getById(id);
    }

	public List<AddProduct> getByCategoryId(long categoryId){
		return addProductDAO.getByCategoryId(categoryId);
	}

	public List<AddProduct> getApprovedByCategoryId(long categoryId){
		return addProductDAO.getApprovedByCategoryId(categoryId);
	}

	public List<AddProduct> getBySellerId(long sellerId){
		return addProductDAO.getBySellerId(sellerId);
	}

	public Long countByCategoryId(long categoryId){
		return addProductDAO.countByCategoryId(categoryId);
	}

	private String normalizeApprovalStatus(String status, String fallback) {
		if (status == null || status.trim().isEmpty()) {
			return fallback;
		}
		String normalized = status.trim().toUpperCase();
		if ("APPROVED".equals(normalized) || "REJECTED".equals(normalized) || "PENDING".equals(normalized)) {
			return normalized;
		}
		return fallback;
	}

	private void notifySeller(AddProduct product, String title, String detail, String type, String level) {
		if (product == null || product.getSeller() == null) return;
		Long userId = product.getSeller().getUser() != null && product.getSeller().getUser().getId() > 0
				? product.getSeller().getUser().getId()
				: null;
		notificationService.seller(
				product.getSeller().getId(),
				userId,
				product.getSeller().getEmail(),
				title,
				detail,
				type,
				level,
				"/seller/products",
				"PRODUCT",
				(long) product.getId()
		);
	}

	private String safe(String value, String fallback) {
		return value == null || value.trim().isEmpty() ? fallback : value.trim();
	}
	
}
