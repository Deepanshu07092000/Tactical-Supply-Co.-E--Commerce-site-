/*--------- Tactical Supply Co. - Core Application Script ---------*/

document.addEventListener("DOMContentLoaded", function() {

	// 1. Safe Carousel Initialization with Fallback Prevention
	const carouselEl = document.getElementById('featuredHeroCarousel');

	if (carouselEl && typeof bootstrap !== 'undefined') {
		const weaponCarousel = new bootstrap.Carousel(carouselEl, {
			interval: 5000, // Autoplay every 5 seconds
			ride: 'carousel',
			wrap: true      // Infinite looping
		});

		// Manually bind the Prev Button action
		const prevBtn = document.querySelector('.carousel-control-prev');
		if (prevBtn) {
			prevBtn.addEventListener('click', function(e) {
				e.preventDefault();
				weaponCarousel.prev();
			});
		}

		// Manually bind the Next Button action
		const nextBtn = document.querySelector('.carousel-control-next');
		if (nextBtn) {
			nextBtn.addEventListener('click', function(e) {
				e.preventDefault();
				weaponCarousel.next();
			});
		}

		// Manually bind bottom indicator dot clicks
		const indicators = document.querySelectorAll('.carousel-indicators button');
		indicators.forEach((indicator, index) => {
			indicator.addEventListener('click', function() {
				weaponCarousel.to(index);
			});
		});
	} else if (!carouselEl) {
		console.warn("Carousel element '#featuredHeroCarousel' not found on this page.");
	} else {
		console.error("Bootstrap JS library failed to initialize before index.js ran.");
	}


	// 2. Dynamic Navbar Highlighting Based on Current Page URL
	const currentPath = window.location.pathname; // Gets the clean path (e.g., /Gun_Armory/Snipers)
	const navLinks = document.querySelectorAll(".nav-category-link");

	// Remove any static HTML 'active' states to prepare for precise matching
	navLinks.forEach(link => link.classList.remove("active"));

	let isMatched = false;
	navLinks.forEach(link => {
		const linkHref = link.getAttribute("href");
		// Check if the link's href matches the current browser location path exactly
		if (linkHref && currentPath === linkHref) {
			link.classList.add("active");
			isMatched = true;
		}
	});

	// Fallback Highlight: If at root or homepage route layout, default active class to Assault Rifles
	if (!isMatched && (currentPath === "/Gun_Armory" || currentPath === "/Gun_Armory/")) {
		const defaultAssaultLink = document.querySelector('a[href*="/Gun_Armory"]');
		if (defaultAssaultLink) {
			defaultAssaultLink.classList.add("active");
		}
	}


	// 3. Navbar Search Input Redirect Routing Logic
	const searchInput = document.getElementById("navbarSearchInput");
	const searchBtn = document.getElementById("navbarSearchBtn");

	// Mapped variations of search queries linked directly to your application controllers
	const targetCategoriesMap = {
		"assault": "/Gun_Armory",
		"rifle": "/Gun_Armory",
		"m4": "/Gun_Armory",
		"ak47": "/Gun_Armory",

		"sniper": "/Gun_Armory/Snipers",
		"snipers": "/Gun_Armory/Snipers",
		"awm": "/Gun_Armory/Snipers",

		"shotgun": "/Gun_Armory/Shotguns",
		"shotshuns": "/Gun_Armory/Shotguns",

		"machine": "/Gun_Armory/Machineguns",
		"lmg": "/Gun_Armory/Machineguns",

		"submachine": "/Gun_Armory/Sub-Machineguns",
		"smg": "/Gun_Armory/Sub-Machineguns",
		"mp5": "/Gun_Armory/Sub-Machineguns",

		"pistol": "/Gun_Armory/Pistols",
		"pistols": "/Gun_Armory/Pistols",

		"accessory": "/Gun_Armory/Accessories",
		"accessories": "/Gun_Armory/Accessories"
	};

	function processSearchRouting() {
		if (!searchInput) return;

		// Sanitize string (lowercase, eliminate extra spaces/special characters)
		const query = searchInput.value.toLowerCase().replace(/[^a-z0-9\s]/g, "").trim();
		if (query === "") return;

		let targetDestination = null;

		// Track down if search input query string contains a defined keyword mapping key
		for (const keyword in targetCategoriesMap) {
			if (query.includes(keyword)) {
				targetDestination = targetCategoriesMap[keyword];
				break;
			}
		}

		// Navigate window location to target destination endpoint if a safe match occurs
		if (targetDestination) {
			window.location.href = targetDestination;
		} else {
			alert("Category match not found. Try searching for alternatives like 'Assault', 'Sniper', 'Shotgun', or 'SMG'.");
		}
	}

	// Trigger on clicking search magnifying glass element
	if (searchBtn) {
		searchBtn.addEventListener("click", processSearchRouting);
	}

	// Trigger on pressing key code 'Enter' inside input control
	if (searchInput) {
		searchInput.addEventListener("keypress", function(e) {
			if (e.key === "Enter") {
				processSearchRouting();
			}
		});
	}


	// 4. Product Grid Slider Left/Right Scrolling Binds
	const scrollTrack = document.getElementById('productSliderTrack');
	const btnLeft = document.getElementById('slideLeftBtn');
	const btnRight = document.getElementById('slideRightBtn');

	if (scrollTrack && btnLeft && btnRight) {
		// Amount to scroll each time an arrow is clicked (width of card + gap)
		const scrollAmount = 304;

		btnLeft.addEventListener('click', function() {
			scrollTrack.scrollBy({
				left: -scrollAmount,
				behavior: 'smooth'
			});
		});

		btnRight.addEventListener('click', function() {
			scrollTrack.scrollBy({
				left: scrollAmount,
				behavior: 'smooth'
			});
		});
	}

	// ==========================================
	// 5. TESTING STAGE: AUTH MODAL & CART ROUTER
	// ==========================================
	const authModalOverlay = document.getElementById("authModalOverlay");
	const closeAuthModalBtn = document.getElementById("closeAuthModalBtn");

	const modalLoginForm = document.getElementById("modalLoginForm");
	const modalSignupForm = document.getElementById("modalSignupForm");
	const modalFormTitle = document.getElementById("modalFormTitle");

	const switchToSignupLink = document.getElementById("modalSwitchToSignup");
	const switchToLoginLink = document.getElementById("modalSwitchToLogin");

	// Check hidden HTML flag to detect login state from Spring Boot
	const loginFlagInput = document.getElementById("isUserLoggedIn");

	function openAuthModal() {
		if (authModalOverlay) {
			authModalOverlay.classList.remove("d-none");
			document.body.style.overflow = "hidden";
		}
	}

	function closeAuthModal() {
		if (authModalOverlay) {
			authModalOverlay.classList.add("d-none");
			document.body.style.overflow = "";
		}
	}

	// Find all 'Add to Cart' buttons across the entire page layout
	const addToCartButtons = document.querySelectorAll(".hero-add-cart-btn, .card-add-btn");

	addToCartButtons.forEach(button => {
		button.addEventListener("click", function(e) {
			e.preventDefault(); // Stop standard default link or button bubble action

			// 1. Read layout state value ('false' if missing)
			const isLoggedIn = loginFlagInput ? loginFlagInput.value === "true" : false;

			if (!isLoggedIn) {
				console.log("🔒 [GUEST TRAPPED]: Prompting Operator Authentication Modal.");
				openAuthModal();
			} else {
				console.log("🟢 [ACCESS GRANTED]: Authenticated Operator Action Detected.");

				// 2. Extract Data Attributes from the clicked HTML button element
				const productId = button.getAttribute("data-id");
				const weaponName = button.getAttribute("data-name");
				const price = button.getAttribute("data-price");

				// 3. Store Data Temporarily inside Browser sessionStorage
				sessionStorage.setItem("lastClickedProductId", productId);
				sessionStorage.setItem("lastClickedWeaponName", weaponName);
				sessionStorage.setItem("lastClickedPrice", price);

				// 4. Print Verification directly into your Browser Developer Console
				console.log("================ CRATE TESTING INTERCEPT ================");
				console.log("✔ Weapon Product ID : ", productId);
				console.log("✔ Weapon Name       : ", weaponName);
				console.log("✔ Base Weapon Price : ₹", price);
				console.log("⚙ Stored cached values securely inside browser sessionStorage.");

				fetch("/Gun_Armory/add-to-cart", {
					method: "POST",
					headers: {
						"Content-Type": "application/json"
					},
					body: JSON.stringify({
						productId: productId,
						productName: weaponName,
						price: parseFloat(price)
					})
				})
					.then(response => response.text())
					.then(data => {
						// If added successfully, immediately refresh the counter badge
						updateNavbarCartCount();
					})
					.catch(error => {
						console.error("Cart Error :", error);
					});
			}
		});
	});

	// Keep remaining close modal configurations intact exactly as they are below
	if (closeAuthModalBtn) {
		closeAuthModalBtn.addEventListener("click", closeAuthModal);
	}
	if (authModalOverlay) {
		authModalOverlay.addEventListener("click", function(e) {
			if (e.target === authModalOverlay) closeAuthModal();
		});
	}
	if (switchToSignupLink) {
		switchToSignupLink.addEventListener("click", function() {
			modalLoginForm.classList.add("d-none");
			modalSignupForm.classList.remove("d-none");
			modalFormTitle.textContent = "OPERATOR REGISTRATION";
		});
	}
	if (switchToLoginLink) {
		switchToLoginLink.addEventListener("click", function() {
			modalSignupForm.classList.add("d-none");
			modalLoginForm.classList.remove("d-none");
			modalFormTitle.textContent = "OPERATOR ACCESS";
		});
	}


	// ==========================================
	//  6. ASYNCHRONOUS AUTH FORM SUBMISSIONS
	// ==========================================
	const modalLoginFormEl = document.getElementById("modalLoginForm");
	const modalSignupFormEl = document.getElementById("modalSignupForm");
	const loginErrorBox = document.getElementById("modalLoginError");
	const signupErrorBox = document.getElementById("modalSignupError");
	const signupPasswordInput = document.getElementById("modalSignupPassword");

	// Helper function to show a flashing error message with a shaking effect
	function triggerFieldError(errorBox, messageString) {
		if (!errorBox) return;

		errorBox.textContent = messageString;
		errorBox.classList.remove("d-none");
		errorBox.classList.add("shake-error");

		// Clear shake layout styling class after animation runs out
		setTimeout(() => {
			errorBox.classList.remove("shake-error");
		}, 400);

		// Clear content feedback and close panel container view after 4 seconds
		setTimeout(() => {
			errorBox.classList.add("d-none");
			errorBox.textContent = "";
		}, 4000);
	}

	// A. Intercept Login Submission Flow
	if (modalLoginFormEl) {
		modalLoginFormEl.addEventListener("submit", function(e) {
			e.preventDefault();

			const formData = new FormData(modalLoginFormEl);

			fetch(modalLoginFormEl.action, {
				method: "POST",
				body: new URLSearchParams(formData)
			})
				.then(response => response.text())
				.then(data => {
					if (data === "SUCCESS") {
						window.location.reload(); // Refresh viewport upon validation clearance
					} else if (data === "INVALID_PASSWORD") {
						triggerFieldError(loginErrorBox, "Invalid Password");
					} else if (data === "USER_NOT_FOUND") {
						triggerFieldError(loginErrorBox, "Operator Account Not Found");
					} else {
						triggerFieldError(loginErrorBox, "Access Denied: Invalid Credentials");
					}
				})
				.catch(err => {
					console.error("Login processing error:", err);
					triggerFieldError(loginErrorBox, "Network connection error");
				});
		});
	}

	// B. Intercept Signup Submission Flow with Custom Regular Expressions
	if (modalSignupFormEl) {
		modalSignupFormEl.addEventListener("submit", function(e) {
			e.preventDefault();

			const passwordValue = signupPasswordInput ? signupPasswordInput.value : "";

			// Evaluates complex conditions (length 8-25, 1 uppercase, 1 lowercase, 1 digit, 1 dynamic special flag symbol)
			const strongPasswordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#])[A-Za-z\d@$!%*?&#]{8,25}$/;

			if (!strongPasswordRegex.test(passwordValue)) {
				triggerFieldError(signupErrorBox, "Password format invalid");
				return;
			}

			const formData = new FormData(modalSignupFormEl);

			fetch(modalSignupFormEl.action, {
				method: "POST",
				body: new URLSearchParams(formData)
			})
				.then(response => response.text())
				.then(data => {
					if (data === "SUCCESS") {
						window.location.reload();
					} else if (data === "USER_EXISTS") {
						triggerFieldError(signupErrorBox, "Email Already Exists");
					} else {
						triggerFieldError(signupErrorBox, "Registration rejected by server");
					}
				})
				.catch(err => {
					console.error("Signup processing error:", err);
					triggerFieldError(signupErrorBox, "Network connection error");
				});
		});
	}

	// ==========================================
	// 7. OPERATOR PROFILE AVATAR INITIALS LOGIC
	// ==========================================
	const userAvatarCircle = document.getElementById("navbarUserAvatar");
	const avatarInitialsText = document.getElementById("avatarInitialsText");
	const loginFlagCheck = document.getElementById("isUserLoggedIn");

	// Helper function to extract initials safely out of any Full Name string values
	function generateOperatorInitials(nameString) {
		if (!nameString || nameString.trim() === "") return "OP";

		// Clean up double-spacing anomalies and split names by blank spaces
		const individualNames = nameString.trim().split(/\s+/);

		let calculatedInitials = "";

		if (individualNames.length >= 2) {
			// Take the first character of the first name and the first character of the last name
			calculatedInitials = individualNames[0].charAt(0) + individualNames[individualNames.length - 1].charAt(0);
		} else if (individualNames.length === 1) {
			// Fallback for single names: extract the first two characters
			calculatedInitials = individualNames[0].substring(0, 2);
		}

		// Return capitalized initials string back safely
		return calculatedInitials.toUpperCase();
	}

	// Main Execution Flow to reveal or hide the avatar circle block dynamically
	const verifyLoginState = loginFlagCheck ? loginFlagCheck.value === "true" : false;

	if (verifyLoginState && userAvatarCircle && avatarInitialsText) {
		const operatorFullName = userAvatarCircle.getAttribute("data-fullname");
		const initialsResult = generateOperatorInitials(operatorFullName);

		avatarInitialsText.textContent = initialsResult;
		userAvatarCircle.classList.remove("d-none");
		userAvatarCircle.classList.add("d-flex");
	}

	// ==========================================
	// EXTRA FEATURE: DYNAMIC NAVBAR CART COUNTER
	// ==========================================
	const cartCountBadge = document.getElementById("cartCount");

	function updateNavbarCartCount() {
		const isLoggedIn = loginFlagInput ? loginFlagInput.value === "true" : false;
		if (!isLoggedIn) return;

		fetch("/Gun_Armory/cart-summary")
			.then(response => {
				if (!response.ok) throw new Error("Summary fetch failed");
				return response.json();
			})
			.then(summaryDto => {
				let totalItems = 0;
				if (summaryDto && summaryDto.cartItems) {
					summaryDto.cartItems.forEach(item => {
						totalItems += item.getQuantity ? item.getQuantity() : (item.quantity || 0);
					});
				}

				if (cartCountBadge) {
					cartCountBadge.textContent = totalItems;
				}
			})
			.catch(error => {
				console.error("❌ [CART COUNTER ERROR]:", error);
			});
	}

	// Run immediately on page load so the current count displays right away
	updateNavbarCartCount();

	// ==========================================
	// 8. TACTICAL OVERLAY DROPDOWN ENGINE
	// ==========================================
	const navbarCartBtn = document.getElementById("navbarCartBtn");
	const tacticalCartDropdown = document.getElementById("tacticalCartDropdown");
	const dropdownItemsContainer = document.getElementById("dropdownItemsContainer");
	const dropdownGrandTotal = document.getElementById("dropdownGrandTotal");

	const btnDropdownClear = document.getElementById("btnDropdownClear");
	const btnDropdownLogout = document.getElementById("btnDropdownLogout");
	const btnDropdownCheckout = document.getElementById("btnDropdownCheckout");

	// Toggles visibility of the overlay window container
	if (navbarCartBtn && tacticalCartDropdown) {
		navbarCartBtn.addEventListener("click", function(e) {
			e.stopPropagation();
			const isLoggedIn = loginFlagInput ? loginFlagInput.value === "true" : false;

			if (!isLoggedIn) {
				openAuthModal();
				return;
			}

			tacticalCartDropdown.classList.toggle("d-none");
			if (!tacticalCartDropdown.classList.contains("d-none")) {
				populateCartDropdown();
			}
		});

		// Close dropdown window instantly if clicking anywhere else on page layout
		document.addEventListener("click", function(e) {
			if (!tacticalCartDropdown.classList.contains("d-none") && !tacticalCartDropdown.contains(e.target)) {
				tacticalCartDropdown.classList.add("d-none");
			}
		});
	}

	// Fetches items data and injects row strings dynamically
	function populateCartDropdown() {
		if (!dropdownItemsContainer) return;

		fetch("/Gun_Armory/cart-summary")
			.then(response => response.json())
			.then(summaryDto => {
				dropdownItemsContainer.innerHTML = "";

				if (!summaryDto.cartItems || summaryDto.cartItems.length === 0) {
					dropdownItemsContainer.innerHTML = `<div class="text-center text-secondary small py-4">Your tactical crate is empty.</div>`;
					dropdownGrandTotal.textContent = "₹0.00";
					return;
				}

				summaryDto.cartItems.forEach(item => {
					const row = document.createElement("div");
					row.className = "cart-dropdown-item-row";
					row.innerHTML = `
                        <div class="item-meta-info">
                            <h5>${item.productName || 'Tactical Asset'}</h5>
                            <p>Qty: ${item.quantity} • Subtotal: ₹${item.subtotal.toFixed(2)}</p>
                        </div>
                        <button type="button" class="btn-item-delete" data-id="${item.productId}" title="Remove Item">
                            <i class="fa-solid fa-trash-can"></i>
                        </button>
                    `;
					dropdownItemsContainer.appendChild(row);
				});

				dropdownGrandTotal.textContent = "₹" + summaryDto.grandTotal.toFixed(2);
				bindRowDeletionEvents();
			})
			.catch(err => console.error("Dropdown extraction pipeline broken:", err));
	}

	// Individual Asset Row Trashing Hook
	function bindRowDeletionEvents() {
		const deleteButtons = dropdownItemsContainer.querySelectorAll(".btn-item-delete");
		deleteButtons.forEach(btn => {
			btn.addEventListener("click", function(e) {
				e.stopPropagation();
				const targetId = btn.getAttribute("data-id");

				fetch(`/Gun_Armory/remove-from-cart/${targetId}`, {
					method: "DELETE"
				})
					.then(response => response.text())
					.then(data => {
						populateCartDropdown();
						if (typeof updateNavbarCartCount === "function") updateNavbarCartCount();
					})
					.catch(err => console.error("Deletion communication anomaly:", err));
			});
		});
	}

	// Clear Entire Crate Button Hook
	if (btnDropdownClear) {
		btnDropdownClear.addEventListener("click", function(e) {
			e.stopPropagation();

			fetch("/Gun_Armory/clear-cart", {
				method: "DELETE"
			})
				.then(() => {
					console.log("[CRATE PURGED]: All operational assets cleared successfully.");
					populateCartDropdown();
					if (typeof updateNavbarCartCount === "function") updateNavbarCartCount();
				})
				.catch(err => console.error("Purging operations failed:", err));
		});
	}

	// Persistent Disconnect Operator Logout Hook
	if (btnDropdownLogout) {
		btnDropdownLogout.addEventListener("click", function(e) {
			e.stopPropagation();

			fetch("/Gun_Armory/logout", { method: "POST" })
				.then(response => response.text())
				.then(data => {
					if (data === "LOGOUT_SUCCESS") {
						console.log("🔒 [OPERATOR DISCONNECTED]: Session invalidated safely. Crate data preserved.");
						window.location.reload();
					}
				})
				.catch(err => console.error("Logout pipeline error:", err));
		});
	}
	
	// ==========================================
	// 9. PROCEED TO CHECKOUT
	// ==========================================
	if (btnDropdownCheckout) {
		btnDropdownCheckout.addEventListener("click", function(e) {
			e.stopPropagation();

			console.log("=========================================");
			console.log("Proceed To Checkout Initiated...");
			console.log("Creating Razorpay Order...");

			fetch("/Gun_Armory/create-order", {
				method: "POST"
			})
				.then(response => {

					if (!response.ok) {
						throw new Error("Failed to create Razorpay Order.");
					}
					return response.json();
				})
				.then(orderResponse => {

					console.log("=========================================");
					console.log("Opening Razorpay Checkout...");
					console.log("=========================================");

					// Razorpay Checkout Configuration
					const options = {

						// Public Key received from Spring Boot
						key: orderResponse.keyId,

						// Amount in Paisa
						amount: orderResponse.amount,

						// Currency
						currency: orderResponse.currency,

						// Merchant Name
						name: "Tactical Supply Co.",

						// Description shown inside Razorpay Popup
						description: "Weapon Purchase",

						// Razorpay Order ID
						order_id: orderResponse.orderId,
						
						prefill: {
							name: document.getElementById("navbarUserAvatar")?.getAttribute("data-fullname") || "Tactical Operator",
							email: "operator@test.com", 
							contact: "9999999999" // 10-digit dummy number triggers Razorpay's local banking routing
						},

						// Called after successful payment
						handler: function(response) {

							console.log("=========================================");
							console.log("PAYMENT SUCCESS");
							console.log("=========================================");

							console.log("Payment ID :", response.razorpay_payment_id);
							console.log("Order ID   :", response.razorpay_order_id);
							console.log("Signature  :", response.razorpay_signature);
							
							
							//--- Send Payment Details To Spring Boot
							fetch("/Gun_Armory/verify-payment", {
								method: "POST",
								headers: {
									"Content-Type": "application/json"
								},

								body: JSON.stringify({
									razorpayPaymentId: response.razorpay_payment_id,
									razorpayOrderId: response.razorpay_order_id,
									razorpaySignature: response.razorpay_signature
								})

							})
								.then(response => response.text())
								.then(data => {

									console.log("=========================================");
									console.log("Spring Boot Response");
									console.log(data);
									console.log("=========================================");

									// =========================================
									// Payment Completed Successfully
									// =========================================

									if (data === "PAYMENT_COMPLETED") {
										console.log("Redirecting To Payment Success Page...");
										window.location.href = "/Gun_Armory/payment-success";
									}
									else {
										console.error("Payment Flow Failed :", data);
										alert("Payment verification failed. Please contact support if the amount was deducted.");
									}

								})

								.catch(error => {
									console.error("Payment Verification Error :", error);
								});
						},

						// Theme Color
						theme: {
							color: "#FFC107"
						}
					};

					// Create Razorpay Object
					const razorpay = new Razorpay(options);

					// Open Razorpay Popup
					razorpay.open();

				})
				.catch(error => {
					console.error("Checkout Error :", error);
				});

		});

	}
});