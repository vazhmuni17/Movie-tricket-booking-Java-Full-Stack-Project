package com.bus;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.bus.beans.Customer;
import com.bus.beans.MovieDetails;
import com.bus.beans.OrderHistory;
import com.bus.beans.Seat;
import com.bus.service.CustomerDao;

@Controller
public class BusController {

	@Autowired
	private CustomerDao dao;

	@Autowired
	private com.bus.jms.BookingProducer bookingProducer;

	@Autowired
	private org.springframework.messaging.simp.SimpMessagingTemplate messagingTemplate;

	// Opening home page
	@GetMapping("/")
	public String home(Model m, HttpSession session) {
		List<MovieDetails> movie2 = dao.getAllMovie();
		m.addAttribute("movieList", movie2);
		m.addAttribute("menu", "home");
		return "index";
	}

	@GetMapping("/booking")
	public String bookingCheck(@RequestParam("movieName") String movieName, Model m, HttpSession session) {
		List<MovieDetails> movie2 = dao.getAllMovie();
		List<String> checkMovie = new ArrayList<>();
		for (MovieDetails string : movie2) {
			checkMovie.add(string.getMovieName());
		}
		if (checkMovie.contains(movieName)) {
			session.setAttribute("movieName", movieName);
			LocalDate now = LocalDate.now();
			LocalDate monthLimit = LocalDate.now();
			String time = "09:00 am";
			List<String> seatNo1 = new ArrayList<String>();
			List<Seat> all = dao.getAllSeat(now, time, movieName);
			for (Seat s : all) {
				for (String s1 : s.getSeatNo()) {
					seatNo1.add(s1);
				}
			}
			m.addAttribute("date", now);
			m.addAttribute("max", monthLimit.plusMonths(1));
			m.addAttribute("min", monthLimit);
			m.addAttribute("time", time);
			m.addAttribute("seats", seatNo1);
			return "home";
		} else {
			return "redirect:/";
		}
	}

	@GetMapping("/register")
	public String register(Model m) {
		m.addAttribute("menu", "register");
		return "register";
	}

	@GetMapping("/loginForm")
	public String loginForm(Model m) {
		m.addAttribute("menu", "login");
		return "login";
	}

	@PostMapping("/save")
	public String save(@ModelAttribute("customer") Customer customer) {
		dao.save(customer);
		return "redirect:/register";
	}

	@PostMapping("/processing")
	public String login(@RequestParam("email") String email, @RequestParam("password") String password,
			HttpSession session, Model m) {
		Customer object = (Customer) session.getAttribute("user");
		if (object != null) {
			return "redirect:/home";
		} else {
			Customer customer = dao.login(email, password);
			if (customer == null) {
				m.addAttribute("failed", "Invalid login");
				return "login";
			} else {
				session.setAttribute("user", customer);
			}
			return "redirect:/home";
		}
	}

	@GetMapping("/home")
	public String mainDashboard(HttpSession session, Model m) {
		session.removeAttribute("bookingdate");
		session.removeAttribute("bookingtime");
		session.removeAttribute("movieName");
		m.addAttribute("menu", "home");
		String message = (String) session.getAttribute("msg");
		m.addAttribute("message", message);
		session.removeAttribute("msg");
		List<MovieDetails> movie2 = dao.getAllMovie();
		m.addAttribute("listMovie", movie2);
		return "main-dashboard";
	}

	@GetMapping("/booking-seat")
	public String getUser(@RequestParam("movieName") String movieName, HttpSession session, Model m) {
		List<MovieDetails> movie2 = dao.getAllMovie();
		List<String> checkMovie = new ArrayList<>();
		for (MovieDetails string : movie2) {
			checkMovie.add(string.getMovieName());
		}
		if (checkMovie.contains(movieName)) {
			session.setAttribute("movieName", movieName);
			LocalDate now = LocalDate.now();
			LocalDate monthLimit = LocalDate.now();
			String time = "09:00 am";
			Customer customer = (Customer) session.getAttribute("user");
			List<String> seatNo1 = new ArrayList<String>();
			List<Seat> all = dao.getAllSeat(now, time, movieName);
			for (Seat s : all) {
				for (String s1 : s.getSeatNo()) {
					seatNo1.add(s1);
				}
			}
			m.addAttribute("date", now);
			m.addAttribute("time", time);
			m.addAttribute("max", monthLimit.plusMonths(1));
			m.addAttribute("min", monthLimit);
			m.addAttribute("seats", seatNo1);
			return "dashboard";
		} else {
			return "redirect:/home";
		}
	}

	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/loginForm?logout";
	}

	@PostMapping("/book-seat")
	public String bookSeat(@ModelAttribute("Seat") Seat seat, @RequestParam("movieName") String movieName,
			@RequestParam(value = "paymentMethod", defaultValue = "UPI") String paymentMethod,
			HttpSession session, Model m) {
		LocalDate currentDate = LocalDate.now();
		ZoneId defaultZoneId = ZoneId.systemDefault();
		Date todayDate = Date.from(currentDate.atStartOfDay(defaultZoneId).toInstant());
		LocalDate date = (LocalDate) session.getAttribute("bookingdate");
		String time = (String) session.getAttribute("bookingtime");
		Customer object = (Customer) session.getAttribute("user");

		if (object == null) {
			return "redirect:/loginForm";
		}
		if (date == null) {
			date = currentDate;
			time = "09:00 am";
		}

		Date date2 = Date.from(date.atStartOfDay(defaultZoneId).toInstant());
		List<Double> price = new ArrayList<Double>();
		double sum = 0;
		double p = 525.22d;
		for (String s : seat.getSeatNo()) {
			sum = sum + p;
			price.add(p);
		}
		seat.setTotal(sum);
		seat.setPrice(price);

		OrderHistory history = new OrderHistory(seat.getSeatNo(), price, sum, movieName, todayDate, date2, time,
				object);
		dao.saveSeat(seat, object, date2, time, movieName);
		dao.saveHistory(history, object);

		session.setAttribute("msg", "your seat book successsfully");

		// ─── Build e-ticket fields ────────────────────────────────────────────
		String seatsStr   = String.join(", ", seat.getSeatNo());
		String showDate   = new SimpleDateFormat("dd MMM yyyy").format(date2);
		String bookingRef = "PSVKJ-" + System.currentTimeMillis();

		// ─── Send HTML e-ticket via JMS ───────────────────────────────────────
		bookingProducer.sendBookingInfo(
				object.getEmail(),
				object.getName(),
				movieName,
				seatsStr,
				showDate,
				time,
				paymentMethod,
				String.valueOf(seat.getTotal()),
				bookingRef
		);

		messagingTemplate.convertAndSend("/topic/seats", seat.getSeatNo());
		return "redirect:/home";
	}

	@GetMapping("/order-history")
	public String history(HttpSession session, Model m) {
		Customer object = (Customer) session.getAttribute("user");
		if (object == null)
			return "redirect:/loginForm";
		List<OrderHistory> list = dao.getAllHistory(object.getBid());
		m.addAttribute("hList", list);
		m.addAttribute("menu", "order");
		return "history";
	}

	@GetMapping("/clear-seats")
	public String eraseSeat(HttpSession session) {
		LocalDate now = LocalDate.now();
		String time = "09:00 am";
		Customer object = (Customer) session.getAttribute("user");
		if (object != null && object.getBid() == 1) {
			String movieName = (String) session.getAttribute("movieName");
			List<Seat> list = dao.getAllSeat(now, time, movieName);
			for (Seat seat : list) {
				dao.delete(seat.getsId());
			}
		}
		return "redirect:/booking-seat";
	}

	@GetMapping("/all-customers-records")
	public String allRecords(Model m, HttpSession session) {
		Customer object = (Customer) session.getAttribute("user");
		if (object != null && object.getBid() == 1) {
			List<Customer> all = dao.getAll();
			m.addAttribute("records", all);
			m.addAttribute("menu", "allusers");
			return "user_records";
		}
		return "redirect:/home";
	}

	@GetMapping("/all-seats/{id}")
	public String allSeats(@PathVariable("id") long id, Model m, HttpSession session) {
		Customer object = (Customer) session.getAttribute("user");
		if (object != null && object.getBid() == 1) {
			List<OrderHistory> list = dao.getAllHistory(id);
			m.addAttribute("seatRecords", list);
			m.addAttribute("menu", "allusers");
			return "seat-records";
		}
		return "redirect:/home";
	}

	@GetMapping("/setting")
	public String getSetting(Model m, HttpSession session) {
		Customer customer = (Customer) session.getAttribute("user");
		if (customer == null)
			return "redirect:/loginForm";
		m.addAttribute("user", customer);
		m.addAttribute("menu", "setting");
		return "setting";
	}

	@GetMapping("/setting/update/{id}")
	public String updateForm(@PathVariable("id") long id, Model m, HttpSession session) {
		Customer customer = (Customer) session.getAttribute("user");
		if (customer == null)
			return "redirect:/loginForm";
		m.addAttribute("menu", "setting");
		return "update-details";
	}

	@PostMapping("/setting/update-details")
	public String updateDetails(@ModelAttribute("customer") Customer cust, HttpSession session) {
		Customer customer = (Customer) session.getAttribute("user");
		if (customer != null) {
			customer.setName(cust.getName());
			customer.setEmail(cust.getEmail());
			dao.updateDetail(customer);
		}
		return "redirect:/setting";
	}

	@PostMapping("/check")
	public String checkDate(@RequestParam("localdate") String date, @RequestParam("localtime") String time, Model m,
			HttpSession session) {
		String movie = (String) session.getAttribute("movieName");
		if (movie == null)
			return "redirect:/home";

		LocalDate now = LocalDate.parse(date);
		session.setAttribute("bookingdate", now);
		session.setAttribute("bookingtime", time);

		List<String> seatNo1 = new ArrayList<String>();
		List<Seat> all = dao.getAllSeat(now, time, movie);
		for (Seat s : all) {
			for (String s1 : s.getSeatNo()) {
				seatNo1.add(s1);
			}
		}

		m.addAttribute("date", now);
		m.addAttribute("max", LocalDate.now().plusMonths(1));
		m.addAttribute("min", LocalDate.now());
		m.addAttribute("time", time);
		m.addAttribute("seats", seatNo1);

		Customer object = (Customer) session.getAttribute("user");
		return (object == null) ? "home" : "dashboard";
	}

	@ExceptionHandler(Exception.class)
	public String handleError(Exception ex, Model m, HttpSession session) {
		Customer object = (Customer) session.getAttribute("user");
		return (object == null) ? "redirect:/loginForm" : "redirect:/home";
	}

	@GetMapping("/manage-movies")
	public String manageMovies(Model m, HttpSession session) {
		Customer user = (Customer) session.getAttribute("user");
		if (user == null || user.getBid() != 1)
			return "redirect:/loginForm";
		List<MovieDetails> movies = dao.getAllMovie();
		m.addAttribute("movieList", movies);
		return "manage-movies";
	}

	@GetMapping("/admin")
	public String adminDashboard(Model m, HttpSession session) {
		Customer user = (Customer) session.getAttribute("user");
		if (user == null || user.getBid() != 1)
			return "redirect:/loginForm";

		List<Customer> users = dao.getAll();
		List<MovieDetails> movies = dao.getAllMovie();

		m.addAttribute("userCount", users.size());
		m.addAttribute("movieCount", movies.size());
		m.addAttribute("menu", "admin");
		return "admin";
	}

	@PostMapping("/save-movie")
	public String saveMovie(@ModelAttribute MovieDetails movie, HttpSession session) {
		Customer user = (Customer) session.getAttribute("user");
		if (user == null || user.getBid() != 1)
			return "redirect:/loginForm";
		dao.saveMovie(movie);
		return "redirect:/manage-movies";
	}

	@GetMapping("/delete-movie/{id}")
	public String deleteMovie(@PathVariable("id") long id, HttpSession session) {
		Customer user = (Customer) session.getAttribute("user");
		if (user == null || user.getBid() != 1)
			return "redirect:/loginForm";
		dao.deleteMovie(id);
		return "redirect:/manage-movies";
	}

}
