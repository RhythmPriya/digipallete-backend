package org.apache.commons.fileupload.servlet;

import java.util.List;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;

import jakarta.servlet.http.HttpServletRequest;

public class ServletFileUpload {

	public ServletFileUpload(DiskFileItemFactory factory) {
		// TODO Auto-generated constructor stub
	}

	public static boolean isMultipartContent(HttpServletRequest request) {
		// TODO Auto-generated method stub
		return false;
	}

	public void setFileSizeMax(int maxFileSize) {
		// TODO Auto-generated method stub
		
	}

	public List<FileItem> parseRequest(HttpServletRequest request) {
		// TODO Auto-generated method stub
		return null;
	}

	public void setSizeMax(int maxRequestSize) {
		// TODO Auto-generated method stub
		
	}

}
