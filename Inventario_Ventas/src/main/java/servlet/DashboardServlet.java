package servlet;

import java.io.IOException;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import dao.ProductoDao;
import dao.VentaDao;
import dao.ClienteDao;
import factory.DaoFactory;
import model.Usuario;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private ProductoDao productoDao;
	private VentaDao ventaDao;
	private ClienteDao clienteDao;
	
	public void init(ServletConfig config) throws ServletException {
		DaoFactory daoFactory = DaoFactory.getDaoFactory(DaoFactory.MYSQL);
		productoDao = daoFactory.getProductoDao();
		ventaDao = daoFactory.getVentaDao();
		clienteDao = daoFactory.getClienteDao();
	}
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		HttpSession session = request.getSession(false);
		
		// Verificar si el usuario está logueado
		if (session == null || session.getAttribute("usuario") == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}
		
		Usuario usuario = (Usuario) session.getAttribute("usuario");
		
		try {
			// Obtener datos para el dashboard
			request.setAttribute("usuario", usuario);
			request.setAttribute("totalProductos", productoDao.listar().size());
			request.setAttribute("totalClientes", clienteDao.listar().size());
			request.setAttribute("totalVentas", ventaDao.listar().size());
			request.setAttribute("productosStockBajo", productoDao.stockBajo());
			request.setAttribute("ultimasVentas", ventaDao.listar()); // Puedes limitar a 5 últimas
			
			// Forward al dashboard
			request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
			
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("error", "Error al cargar dashboard");
			request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
		}
	}
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doGet(request, response);
	}
}