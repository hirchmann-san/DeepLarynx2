const state = {
    buildings: [],
    selectedBuilding: null,
    selectedFloorId: null,
    selectedRoomId: null,
    user: null,
    authMode: "login",
    pendingReservationAfterLogin: false,
    calendarWeekOffset: 0
};

const userStorageKey = "roomReservationUser";

const buildingView = document.getElementById("buildingView");
const buildingMenuView = document.getElementById("buildingMenuView");
const reservationView = document.getElementById("reservationView");
const calendarView = document.getElementById("calendarView");
const adminView = document.getElementById("adminView");
const notificationsView = document.getElementById("notificationsView");
const reportsView = document.getElementById("reportsView");

const buildingGrid = document.getElementById("buildingGrid");
const selectedBuildingTitle = document.getElementById("selectedBuildingTitle");
const reservationBuildingName = document.getElementById("reservationBuildingName");
const calendarBuildingName = document.getElementById("calendarBuildingName");
const adminBuildingName = document.getElementById("adminBuildingName");

const floorSelect = document.getElementById("floorSelect");
const roomSelect = document.getElementById("roomSelect");
const minCapacityInput = document.getElementById("minCapacityInput");
const searchRoomsButton = document.getElementById("searchRoomsButton");
const reservationForm = document.getElementById("reservationForm");
const reservationMessage = document.getElementById("reservationMessage");
const weekCalendarGrid = document.getElementById("weekCalendarGrid");
const calendarWeekLabel = document.getElementById("calendarWeekLabel");
const emptyCalendarMessage = document.getElementById("emptyCalendarMessage");

const currentUserName = document.getElementById("currentUserName");
const notificationsButton = document.getElementById("notificationsButton");
const loginButton = document.getElementById("loginButton");
const logoutButton = document.getElementById("logoutButton");
const authModal = document.getElementById("authModal");
const authForm = document.getElementById("authForm");
const authTitle = document.getElementById("authTitle");
const authSubtitle = document.getElementById("authSubtitle");
const authNameLabel = document.getElementById("authNameLabel");
const authNameInput = document.getElementById("authNameInput");
const authEmailInput = document.getElementById("authEmailInput");
const authPasswordInput = document.getElementById("authPasswordInput");
const authErrorMessage = document.getElementById("authErrorMessage");
const showLoginButton = document.getElementById("showLoginButton");
const showRegisterButton = document.getElementById("showRegisterButton");
const cancelAuthButton = document.getElementById("cancelAuthButton");
const userNameInput = document.getElementById("userNameInput");
const reservationDateInput = document.getElementById("reservationDateInput");
const startTimeInput = document.getElementById("startTimeInput");
const endTimeInput = document.getElementById("endTimeInput");

const adminRoomForm = document.getElementById("adminRoomForm");
const adminFormTitle = document.getElementById("adminFormTitle");
const adminRoomIdInput = document.getElementById("adminRoomIdInput");
const adminFloorSelect = document.getElementById("adminFloorSelect");
const adminRoomNameInput = document.getElementById("adminRoomNameInput");
const adminCapacityInput = document.getElementById("adminCapacityInput");
const adminEquipmentInput = document.getElementById("adminEquipmentInput");
const adminStatusSelect = document.getElementById("adminStatusSelect");
const adminMaxHoursInput = document.getElementById("adminMaxHoursInput");
const adminRoomList = document.getElementById("adminRoomList");
const adminMessage = document.getElementById("adminMessage");
const clearAdminFormButton = document.getElementById("clearAdminFormButton");
const adminUserList = document.getElementById("adminUserList");
const adminUserMessage = document.getElementById("adminUserMessage");

const notificationsList = document.getElementById("notificationsList");
const reportsStatsGrid = document.getElementById("reportsStatsGrid");
const downloadCsvButton = document.getElementById("downloadCsvButton");
const downloadPdfButton = document.getElementById("downloadPdfButton");

function showView(view) {
    buildingView.classList.add("hidden");
    buildingMenuView.classList.add("hidden");
    reservationView.classList.add("hidden");
    calendarView.classList.add("hidden");
    adminView.classList.add("hidden");
    notificationsView.classList.add("hidden");
    reportsView.classList.add("hidden");
    view.classList.remove("hidden");
}

function buildingSvg() {
    return `
        <svg class="building-outline" viewBox="0 0 120 130" aria-hidden="true">
            <path d="M18 112 L18 42 L48 24 L78 42 L78 112"></path>
            <path d="M78 58 L102 46 L102 112"></path>
            <line x1="10" y1="112" x2="110" y2="112"></line>
            <rect x="32" y="54" width="10" height="12"></rect>
            <rect x="54" y="54" width="10" height="12"></rect>
            <rect x="32" y="78" width="10" height="12"></rect>
            <rect x="54" y="78" width="10" height="12"></rect>
            <rect x="84" y="72" width="9" height="11"></rect>
        </svg>
    `;
}

async function fetchJson(url, options = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        let message = `Request failed with status ${response.status}`;
        try {
            const errorBody = await response.json();
            message = errorBody.message || errorBody.error || message;
        } catch (error) {
            // Some responses are not JSON. Keep the fallback message in that case.
        }
        throw new Error(message);
    }

    return response.json();
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#039;");
}

async function loadBuildings() {
    try {
        state.buildings = await fetchJson("/api/buildings");
        renderBuildings();
    } catch (error) {
        buildingGrid.innerHTML = `<div class="message error">Could not load buildings: ${escapeHtml(error.message)}</div>`;
    }
}

function loadSavedUser() {
    const savedUser = localStorage.getItem(userStorageKey);

    if (savedUser) {
        try {
            state.user = JSON.parse(savedUser);
        } catch (error) {
            localStorage.removeItem(userStorageKey);
            state.user = null;
        }
    }

    updateUserDisplay();
}

function saveUser(user) {
    state.user = user;
    localStorage.setItem(userStorageKey, JSON.stringify(user));
    updateUserDisplay();
    fillReservationUserName();
}

function isAdmin() {
    return state.user && state.user.role === "ADMIN";
}

function isTeacher() {
    return state.user && (state.user.role === "TEACHER" || state.user.role === "ADMIN");
}

function updateUserDisplay() {
    currentUserName.textContent = state.user ? `${state.user.name} (${state.user.role})` : "Guest";
    loginButton.classList.toggle("hidden", Boolean(state.user));
    logoutButton.classList.toggle("hidden", !state.user);
    notificationsButton.classList.toggle("hidden", !state.user);
    updateAdminControls();
}

function updateAdminControls() {
    document.querySelectorAll(".admin-only").forEach((element) => {
        element.classList.toggle("hidden", !isAdmin());
    });
    document.querySelectorAll(".teacher-only").forEach((element) => {
        element.classList.toggle("hidden", !isTeacher());
    });
}

function showAuthModal(mode = "login", message = "") {
    setAuthMode(mode);
    setAuthError(message);
    authModal.classList.remove("hidden");

    if (state.authMode === "register") {
        authNameInput.focus();
    } else {
        authEmailInput.focus();
    }
}

function hideAuthModal() {
    authModal.classList.add("hidden");
}

function logout() {
    localStorage.removeItem(userStorageKey);
    state.user = null;
    updateUserDisplay();
    fillReservationUserName();
    showView(buildingView);
}

function setAuthMode(mode) {
    state.authMode = mode;
    const isRegister = mode === "register";

    authTitle.textContent = isRegister ? "Create Account" : "Login";
    authSubtitle.textContent = isRegister
        ? "Create a simple account stored in PostgreSQL."
        : "Login to create room reservations.";

    authNameLabel.classList.toggle("hidden", !isRegister);
    authNameInput.required = isRegister;
    showLoginButton.classList.toggle("active", !isRegister);
    showRegisterButton.classList.toggle("active", isRegister);
    setAuthError("");
}

function setAuthError(message) {
    authErrorMessage.textContent = message;
    authErrorMessage.classList.toggle("hidden", !message);
}

async function submitAuth(event) {
    event.preventDefault();
    setAuthError("");

    const isRegister = state.authMode === "register";
    const requestBody = isRegister
        ? {
            name: authNameInput.value.trim(),
            email: authEmailInput.value.trim(),
            password: authPasswordInput.value
        }
        : {
            email: authEmailInput.value.trim(),
            password: authPasswordInput.value
        };

    try {
        const user = await fetchJson(`/api/auth/${state.authMode}`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestBody)
        });

        saveUser(user);
        authForm.reset();
        hideAuthModal();

        if (state.pendingReservationAfterLogin) {
            state.pendingReservationAfterLogin = false;
            await openReservationView();
        }
    } catch (error) {
        setAuthError(error.message);
    }
}

function renderBuildings() {
    buildingGrid.innerHTML = "";

    state.buildings.forEach((building) => {
        const card = document.createElement("button");
        card.className = "building-card";
        card.type = "button";
        card.innerHTML = `
            <div>
                <h3 class="building-name">${escapeHtml(building.name)}</h3>
                <p class="building-address">${escapeHtml(building.address || "No address")}</p>
            </div>
            ${buildingSvg()}
        `;
        card.addEventListener("click", () => selectBuilding(building));
        buildingGrid.appendChild(card);
    });
}

function selectBuilding(building) {
    state.selectedBuilding = building;
    selectedBuildingTitle.textContent = building.name;
    updateAdminControls();
    showView(buildingMenuView);
}

async function openReservationView() {
    if (!state.user) {
        state.pendingReservationAfterLogin = true;
        showAuthModal("login", "Please login or register before creating a reservation.");
        return;
    }

    resetReservationForm();
    reservationBuildingName.textContent = state.selectedBuilding.name;
    showView(reservationView);
    await loadFloors();
}

async function loadFloors() {
    floorSelect.innerHTML = `<option value="">Select floor</option>`;
    roomSelect.innerHTML = `<option value="">Select room</option>`;
    roomSelect.disabled = true;

    const floors = await fetchJson(`/api/floors?buildingId=${state.selectedBuilding.id}`);
    floors.forEach((floor) => {
        const option = document.createElement("option");
        option.value = floor.id;
        option.textContent = `Floor ${floor.number}`;
        floorSelect.appendChild(option);
    });
}

async function searchRooms() {
    resetRoomSelect("Select room");
    setReservationMessage("", "");

    if (!floorSelect.value) {
        return;
    }

    const filters = getRoomSearchFilters();

    try {
        const rooms = await fetchJson(`/api/rooms?floorId=${filters.floorId}`);
        renderRoomOptions(
            filterRoomsOnClient(rooms, filters),
            "No rooms match minimum capacity"
        );
    } catch (error) {
        setReservationMessage(error.message, "error");
    }
}

function getRoomSearchFilters() {
    const minCapacityText = minCapacityInput.value.trim();
    const minCapacity = minCapacityText ? Number(minCapacityText) : null;

    return {
        floorId: String(floorSelect.value),
        minCapacity: Number.isFinite(minCapacity) ? minCapacity : null
    };
}

function filterRoomsOnClient(rooms, filters) {
    return rooms
        .filter((room) => String(room.floorId) === filters.floorId)
        .filter((room) => filters.minCapacity === null || Number(room.capacity) >= filters.minCapacity);
}

async function loadRoomsByFloor(floorId) {
    resetRoomSelect("Select room");
    setReservationMessage("", "");

    if (!floorId) {
        return;
    }

    try {
        const rooms = await fetchJson(`/api/rooms?floorId=${floorId}`);
        renderRoomOptions(rooms, "No rooms on this floor");
    } catch (error) {
        setReservationMessage(error.message, "error");
    }
}

function renderRoomOptions(rooms, emptyText = "No rooms match minimum capacity") {
    resetRoomSelect("Select room");

    if (rooms.length === 0) {
        resetRoomSelect(emptyText);
        return;
    }

    rooms.forEach((room) => {
        const option = document.createElement("option");
        option.value = room.id;
        option.textContent = `${room.name} (${room.capacity} seats, ${room.status}, max ${room.maxReservationHours}h)`;
        roomSelect.appendChild(option);
    });

    roomSelect.disabled = false;
}

function resetRoomSelect(placeholderText) {
    state.selectedRoomId = null;
    roomSelect.innerHTML = "";
    roomSelect.disabled = true;

    const placeholderOption = document.createElement("option");
    placeholderOption.value = "";
    placeholderOption.textContent = placeholderText;
    roomSelect.appendChild(placeholderOption);
}

function combineDateAndTime(dateValue, timeValue) {
    if (!dateValue || !timeValue) {
        return "";
    }

    const normalizedTime = timeValue.length === 5 ? `${timeValue}:00` : timeValue;
    return `${dateValue}T${normalizedTime}`;
}

async function createReservation(event) {
    event.preventDefault();
    setReservationMessage("", "");

    if (!state.user) {
        state.pendingReservationAfterLogin = true;
        showAuthModal("login", "Please login or register before creating a reservation.");
        return;
    }

    if (!roomSelect.value) {
        setReservationMessage("Please select a room first.", "error");
        return;
    }

    const requestBody = {
        roomId: Number(roomSelect.value),
        userName: state.user.name,
        startTime: combineDateAndTime(reservationDateInput.value, startTimeInput.value),
        endTime: combineDateAndTime(reservationDateInput.value, endTimeInput.value)
    };

    try {
        await fetchJson("/api/reservations", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestBody)
        });

        setReservationMessage("Reservation created successfully.", "success");
        reservationForm.reset();
        roomSelect.disabled = true;
        fillReservationUserName();
        setDefaultReservationDate();
    } catch (error) {
        setReservationMessage(error.message, "error");
    }
}

function setReservationMessage(text, type) {
    reservationMessage.textContent = text;
    reservationMessage.className = "message hidden";

    if (text) {
        reservationMessage.classList.remove("hidden");
        reservationMessage.classList.add(type);
    }
}

function resetReservationForm() {
    reservationForm.reset();
    setReservationMessage("", "");
    roomSelect.disabled = true;
    fillReservationUserName();
    setDefaultReservationDate();
}

function fillReservationUserName() {
    userNameInput.value = state.user ? state.user.name : "";
}

function updateTodayButton() {
    document.getElementById("todayButton").disabled = state.calendarWeekOffset === 0;
}

function setDefaultReservationDate() {
    const now = new Date();
    const localDate = new Date(now.getTime() - now.getTimezoneOffset() * 60000)
        .toISOString()
        .slice(0, 10);
    reservationDateInput.value = localDate;
}

async function openCalendarView() {
    state.calendarWeekOffset = 0;
    calendarBuildingName.textContent = state.selectedBuilding.name;
    showView(calendarView);
    await loadCalendarWeek();
}

async function loadCalendarWeek() {
    console.log("loadCalendarWeek called, offset:", state.calendarWeekOffset);
    weekCalendarGrid.innerHTML = "";
    emptyCalendarMessage.classList.add("hidden");
    updateTodayButton();

    const weekDays = getCurrentWeekDays(state.calendarWeekOffset);

    // Update label immediately so the user sees the week change at once,
    // before the network fetch completes.
    calendarWeekLabel.textContent = `${formatShortDate(weekDays[0])} - ${formatShortDate(weekDays[6])}`;

    const weekStart = weekDays[0];
    const weekEnd = new Date(weekDays[6]);
    weekEnd.setHours(23, 59, 59, 999);

    try {
        const all = await fetchJson("/api/reservations");
        const filtered = all.filter((r) => {
            const start = new Date(r.startTime);
            return r.buildingName === state.selectedBuilding.name &&
                   r.status === "ACTIVE" &&
                   start >= weekStart && start <= weekEnd;
        });
        renderReservations(filtered);
    } catch (error) {
        weekCalendarGrid.innerHTML = `<div class="message error">Could not load reservations: ${escapeHtml(error.message)}</div>`;
    }
}

function renderReservations(reservations) {
    const weekDays = getCurrentWeekDays(state.calendarWeekOffset);
    calendarWeekLabel.textContent = `${formatShortDate(weekDays[0])} - ${formatShortDate(weekDays[6])}`;
    weekCalendarGrid.innerHTML = "";

    if (reservations.length === 0) {
        emptyCalendarMessage.classList.remove("hidden");
    }

    weekDays.forEach((day) => {
        const dayReservations = reservations.filter((reservation) => isSameDate(reservation.startTime, day));
        const dayColumn = document.createElement("div");
        dayColumn.className = "calendar-day";
        dayColumn.innerHTML = `
            <div class="calendar-day-header">
                <span class="calendar-day-name">${formatWeekday(day)}</span>
                <span class="calendar-day-date">${formatShortDate(day)}</span>
            </div>
            <div class="calendar-day-body"></div>
        `;
        const dayBody = dayColumn.querySelector(".calendar-day-body");

        dayReservations
            .sort((first, second) => first.startTime.localeCompare(second.startTime))
            .forEach((reservation) => {
                dayBody.appendChild(createReservationCard(reservation));
            });

        weekCalendarGrid.appendChild(dayColumn);
    });
}

function createReservationCard(reservation) {
    const card = document.createElement("article");
    card.className = "calendar-reservation-card";

    const isExpired = reservation.status === "ACTIVE" && new Date(reservation.endTime) <= new Date();
    const displayStatus = isExpired ? "EXPIRED" : reservation.status;
    card.dataset.status = displayStatus;

    card.innerHTML = `
        <h3>${escapeHtml(reservation.roomName)}</h3>
        <p>${escapeHtml(reservation.userName)}</p>
        <p class="reservation-time">${formatTime(reservation.startTime)} - ${formatTime(reservation.endTime)}</p>
        <span class="calendar-status">${displayStatus}</span>
    `;

    if (canCancelReservation(reservation)) {
        const cancelButton = document.createElement("button");
        cancelButton.className = "danger-button";
        cancelButton.type = "button";
        cancelButton.textContent = "Cancel";
        cancelButton.addEventListener("click", () => cancelReservation(reservation.id));
        card.appendChild(cancelButton);
    }

    return card;
}

function canCancelReservation(reservation) {
    if (!state.user || reservation.status !== "ACTIVE") {
        return false;
    }

    const now = new Date();
    const startsInFuture = new Date(reservation.startTime) > now;
    const notExpired     = new Date(reservation.endTime)   > now;
    const belongsToUser  = reservation.userName === state.user.name;

    return startsInFuture && notExpired && (isAdmin() || belongsToUser);
}

async function cancelReservation(id) {
    if (!confirm("Are you sure you want to cancel this reservation?")) {
        return;
    }

    try {
        await fetchJson(`/api/reservations/${id}/cancel`, {
            method: "PATCH"
        });
        await loadCalendarWeek();
    } catch (error) {
        alert(error.message);
    }
}

async function openAdminView() {
    if (!isAdmin()) {
        return;
    }

    resetAdminForm();
    adminBuildingName.textContent = state.selectedBuilding.name;
    showView(adminView);
    await loadAdminFloors();
    await loadAdminUsers();
}

async function loadAdminFloors() {
    adminFloorSelect.innerHTML = "";
    const floors = await fetchJson(`/api/floors?buildingId=${state.selectedBuilding.id}`);

    floors.forEach((floor) => {
        const option = document.createElement("option");
        option.value = floor.id;
        option.textContent = `Floor ${floor.number}`;
        adminFloorSelect.appendChild(option);
    });

    await loadAdminRooms();
}

async function loadAdminRooms() {
    adminRoomList.innerHTML = "";

    if (!adminFloorSelect.value) {
        adminRoomList.innerHTML = `<div class="message">Select a floor first.</div>`;
        return;
    }

    try {
        const rooms = await fetchJson(`/api/rooms?floorId=${adminFloorSelect.value}`);
        renderAdminRooms(rooms);
    } catch (error) {
        adminRoomList.innerHTML = `<div class="message error">${escapeHtml(error.message)}</div>`;
    }
}

function renderAdminRooms(rooms) {
    if (rooms.length === 0) {
        adminRoomList.innerHTML = `<div class="message">No rooms on this floor yet.</div>`;
        return;
    }

    rooms.forEach((room) => {
        const card = document.createElement("article");
        card.className = "admin-room-card";
        card.innerHTML = `
            <div>
                <h3>${escapeHtml(room.name)}</h3>
                <p>${room.capacity} seats | ${escapeHtml(room.status)} | max ${room.maxReservationHours}h</p>
                <p>${escapeHtml(room.equipment || "No equipment")}</p>
            </div>
            <div class="admin-room-actions">
                <button class="small-button" type="button">Edit</button>
                <button class="small-button" type="button" data-status="AVAILABLE">Available</button>
                <button class="small-button" type="button" data-status="OCCUPIED">Occupied</button>
                <button class="small-button" type="button" data-status="MAINTENANCE">Maintenance</button>
            </div>
        `;

        const buttons = card.querySelectorAll("button");
        buttons[0].addEventListener("click", () => fillAdminForm(room));
        buttons.forEach((button) => {
            const status = button.getAttribute("data-status");
            if (status) {
                button.addEventListener("click", () => updateRoomStatus(room.id, status));
            }
        });

        adminRoomList.appendChild(card);
    });
}

function fillAdminForm(room) {
    adminFormTitle.textContent = "Edit Room";
    adminRoomIdInput.value = room.id;
    adminFloorSelect.value = room.floorId;
    adminRoomNameInput.value = room.name;
    adminCapacityInput.value = room.capacity;
    adminEquipmentInput.value = room.equipment || "";
    adminStatusSelect.value = room.status;
    adminMaxHoursInput.value = room.maxReservationHours || 4;
    setAdminMessage("", "");
}

function resetAdminForm() {
    adminRoomForm.reset();
    adminFormTitle.textContent = "Add Room";
    adminRoomIdInput.value = "";
    adminStatusSelect.value = "AVAILABLE";
    adminMaxHoursInput.value = 4;
    setAdminMessage("", "");
}

async function saveAdminRoom(event) {
    event.preventDefault();
    setAdminMessage("", "");

    const roomId = adminRoomIdInput.value;
    const requestBody = {
        name: adminRoomNameInput.value.trim(),
        capacity: Number(adminCapacityInput.value),
        equipment: adminEquipmentInput.value.trim() || null,
        status: adminStatusSelect.value,
        maxReservationHours: Number(adminMaxHoursInput.value),
        floorId: Number(adminFloorSelect.value)
    };

    try {
        await fetchJson(roomId ? `/api/rooms/${roomId}` : "/api/rooms", {
            method: roomId ? "PUT" : "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestBody)
        });

        resetAdminForm();
        setAdminMessage("Room saved successfully.", "success");
        await loadAdminRooms();
    } catch (error) {
        setAdminMessage(error.message, "error");
    }
}

async function updateRoomStatus(roomId, status) {
    try {
        await fetchJson(`/api/rooms/${roomId}/status`, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ status })
        });
        setAdminMessage(`Room status changed to ${status}.`, "success");
        await loadAdminRooms();
    } catch (error) {
        setAdminMessage(error.message, "error");
    }
}

async function loadAdminUsers() {
    adminUserList.innerHTML = "";
    setAdminUserMessage("", "");

    try {
        const users = await fetchJson("/api/users");
        renderAdminUsers(users);
    } catch (error) {
        setAdminUserMessage(error.message, "error");
    }
}

function renderAdminUsers(users) {
    if (users.length === 0) {
        adminUserList.innerHTML = `<div class="message">No users found.</div>`;
        return;
    }

    users.forEach((user) => {
        const card = document.createElement("article");
        card.className = "admin-room-card";
        card.innerHTML = `
            <div>
                <h3>${escapeHtml(user.name)}</h3>
                <p>${escapeHtml(user.email)}</p>
            </div>
            <div class="admin-room-actions">
                <select class="user-role-select">
                    <option value="USER" ${user.role === "USER" ? "selected" : ""}>USER</option>
                    <option value="TEACHER" ${user.role === "TEACHER" ? "selected" : ""}>TEACHER</option>
                    <option value="ADMIN" ${user.role === "ADMIN" ? "selected" : ""}>ADMIN</option>
                    <option value="BANNED" ${user.role === "BANNED" ? "selected" : ""}>BANNED</option>
                </select>
                <button class="small-button" type="button">Save</button>
                <span class="user-role-message"></span>
            </div>
        `;

        const select = card.querySelector(".user-role-select");
        const saveButton = card.querySelector("button");
        const messageSpan = card.querySelector(".user-role-message");
        saveButton.addEventListener("click", () => updateUserRole(user.id, select.value, messageSpan));

        adminUserList.appendChild(card);
    });
}

async function updateUserRole(userId, role, messageEl) {
    messageEl.textContent = "";

    try {
        await fetchJson(`/api/users/${userId}/role`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ role })
        });
        messageEl.textContent = "Saved.";
        messageEl.style.color = "green";
    } catch (error) {
        messageEl.textContent = error.message;
        messageEl.style.color = "red";
    }
}

function setAdminUserMessage(text, type) {
    adminUserMessage.textContent = text;
    adminUserMessage.className = "message hidden";

    if (text) {
        adminUserMessage.classList.remove("hidden");
        adminUserMessage.classList.add(type);
    }
}

function setAdminMessage(text, type) {
    adminMessage.textContent = text;
    adminMessage.className = "message hidden";

    if (text) {
        adminMessage.classList.remove("hidden");
        adminMessage.classList.add(type);
    }
}

async function openNotificationsView() {
    if (!state.user) {
        showAuthModal("login", "Please login to see notifications.");
        return;
    }

    notificationsList.innerHTML = "";
    showView(notificationsView);

    try {
        const notifications = await fetchJson(`/api/notifications?userName=${encodeURIComponent(state.user.name)}`);
        renderNotifications(notifications);
    } catch (error) {
        notificationsList.innerHTML = `<div class="message error">${escapeHtml(error.message)}</div>`;
    }
}

function renderNotifications(notifications) {
    if (notifications.length === 0) {
        notificationsList.innerHTML = `<div class="message">No notifications yet.</div>`;
        return;
    }

    notifications.forEach((notification) => {
        const card = document.createElement("article");
        card.className = "notification-card";
        card.innerHTML = `
            <h3>${escapeHtml(notification.message)}</h3>
            <p>${formatDateTime(notification.createdAt)}</p>
        `;
        notificationsList.appendChild(card);
    });
}

async function openReportsView() {
    if (!isTeacher()) {
        return;
    }

    reportsStatsGrid.innerHTML = "";
    showView(reportsView);

    try {
        const [stats, reservations] = await Promise.all([
            fetchJson("/api/reports/reservations/stats"),
            fetchJson("/api/reservations")
        ]);

        const now = new Date();
        const activeCount    = reservations.filter(r => r.status === "ACTIVE"    && new Date(r.endTime) > now).length;
        const expiredCount   = reservations.filter(r => r.status === "ACTIVE"    && new Date(r.endTime) <= now).length;
        const cancelledCount = reservations.filter(r => r.status === "CANCELLED").length;

        renderReports({
            ...stats,
            activeReservations:   activeCount,
            expiredReservations:  expiredCount,
            cancelledReservations: cancelledCount
        });
    } catch (error) {
        reportsStatsGrid.innerHTML = `<div class="message error">${escapeHtml(error.message)}</div>`;
    }
}

function renderReports(stats) {
    const perBuilding = Object.entries(stats.reservationsPerBuilding || {})
        .map(([buildingName, count]) => `<li>${escapeHtml(buildingName)}: ${count}</li>`)
        .join("");

    reportsStatsGrid.innerHTML = `
        <article class="stat-card">
            <span>Total reservations</span>
            <strong>${stats.totalReservations}</strong>
        </article>
        <article class="stat-card">
            <span>Active</span>
            <strong>${stats.activeReservations}</strong>
        </article>
        <article class="stat-card">
            <span>Expired</span>
            <strong>${stats.expiredReservations}</strong>
        </article>
        <article class="stat-card">
            <span>Cancelled</span>
            <strong>${stats.cancelledReservations}</strong>
        </article>
        <article class="stat-card">
            <span>Most reserved room</span>
            <strong>${escapeHtml(stats.mostReservedRoom || "No data")}</strong>
        </article>
        <article class="stat-card wide-stat-card">
            <span>Reservations per building</span>
            <ul>${perBuilding || "<li>No data</li>"}</ul>
        </article>
    `;
}

const polishChars = {
    'ą': 'a', 'ć': 'c', 'ę': 'e', 'ł': 'l', 'ń': 'n',
    'ó': 'o', 'ś': 's', 'ź': 'z', 'ż': 'z',
    'Ą': 'A', 'Ć': 'C', 'Ę': 'E', 'Ł': 'L', 'Ń': 'N',
    'Ó': 'O', 'Ś': 'S', 'Ź': 'Z', 'Ż': 'Z'
};

function depolish(str) {
    return String(str).replace(/[ąćęłńóśźżĄĆĘŁŃÓŚŹŻ]/g, ch => polishChars[ch] || ch);
}

async function exportPdf() {
    try {
        const reservations = await fetchJson("/api/reservations");
        const { jsPDF } = window.jspdf;
        const doc = new jsPDF({ orientation: "landscape" });

        const pageW = doc.internal.pageSize.getWidth();
        const pageH = doc.internal.pageSize.getHeight();
        const marginLeft = 14;

        doc.setFontSize(16);
        doc.text("Reservations Report", marginLeft, 18);
        doc.setFontSize(9);
        doc.text(`Generated: ${new Date().toLocaleDateString()}`, marginLeft, 25);

        const cols = [
            { header: "ID",       w: 18 },
            { header: "Room",     w: 32 },
            { header: "Building", w: 45 },
            { header: "User",     w: 45 },
            { header: "Start",    w: 38 },
            { header: "End",      w: 38 },
            { header: "Status",   w: 24 }
        ];

        let y = 34;

        const drawRow = (values, bold) => {
            doc.setFont(undefined, bold ? "bold" : "normal");
            let x = marginLeft;
            values.forEach((text, i) => {
                doc.text(depolish(String(text ?? "")).slice(0, 22), x, y);
                x += cols[i].w;
            });
            y += 6;
        };

        drawRow(cols.map((c) => c.header), true);
        doc.setLineWidth(0.2);
        doc.line(marginLeft, y - 3, pageW - marginLeft, y - 3);

        const now = new Date();
        reservations.forEach((r) => {
            if (y > pageH - 15) {
                doc.addPage();
                y = 18;
            }
            const displayStatus = r.status === "ACTIVE" && new Date(r.endTime) <= now
                ? "EXPIRED"
                : r.status;
            drawRow([
                r.id, r.roomName, r.buildingName, r.userName,
                formatDateTime(r.startTime), formatDateTime(r.endTime), displayStatus
            ], false);
        });

        doc.save("reservations.pdf");
    } catch (error) {
        alert(`Could not export PDF: ${error.message}`);
    }
}

function getCurrentWeekDays(offset = 0) {
    const today = new Date();
    const day = today.getDay();
    const distanceFromMonday = day === 0 ? -6 : 1 - day;
    const monday = new Date(today);
    monday.setHours(0, 0, 0, 0);
    monday.setDate(today.getDate() + distanceFromMonday + offset * 7);

    return Array.from({ length: 7 }, (_, index) => {
        const date = new Date(monday);
        date.setDate(monday.getDate() + index);
        return date;
    });
}

function isSameDate(dateTimeValue, date) {
    const reservationDate = new Date(dateTimeValue);
    return reservationDate.getFullYear() === date.getFullYear() &&
        reservationDate.getMonth() === date.getMonth() &&
        reservationDate.getDate() === date.getDate();
}

function formatWeekday(date) {
    return date.toLocaleDateString("en-US", { weekday: "long" });
}

function formatShortDate(date) {
    return date.toLocaleDateString("en-US", { month: "short", day: "numeric" });
}

function formatTime(value) {
    if (!value) {
        return "";
    }
    return value.slice(11, 16);
}

function formatDateTime(value) {
    if (!value) {
        return "";
    }
    return `${value.slice(0, 10)} ${value.slice(11, 16)}`;
}

document.getElementById("backToBuildingsButton").addEventListener("click", () => showView(buildingView));
document.getElementById("backToMenuFromReservationButton").addEventListener("click", () => showView(buildingMenuView));
document.getElementById("backToMenuFromCalendarButton").addEventListener("click", () => showView(buildingMenuView));
const _prevWeekBtn = document.getElementById("prevWeekButton");
const _nextWeekBtn = document.getElementById("nextWeekButton");
const _todayBtn    = document.getElementById("todayButton");
console.log("nav buttons found:", { _prevWeekBtn, _nextWeekBtn, _todayBtn });

if (_prevWeekBtn) {
    _prevWeekBtn.addEventListener("click", async () => {
        state.calendarWeekOffset -= 1;
        console.log("prev clicked, offset:", state.calendarWeekOffset);
        await loadCalendarWeek();
    });
} else {
    console.error("prevWeekButton not found in DOM");
}

if (_nextWeekBtn) {
    _nextWeekBtn.addEventListener("click", async () => {
        state.calendarWeekOffset += 1;
        console.log("next clicked, offset:", state.calendarWeekOffset);
        await loadCalendarWeek();
    });
} else {
    console.error("nextWeekButton not found in DOM");
}

if (_todayBtn) {
    _todayBtn.addEventListener("click", async () => {
        state.calendarWeekOffset = 0;
        console.log("today clicked, offset:", state.calendarWeekOffset);
        await loadCalendarWeek();
    });
} else {
    console.error("todayButton not found in DOM");
}
document.getElementById("backToMenuFromAdminButton").addEventListener("click", () => showView(buildingMenuView));
document.getElementById("backFromNotificationsButton").addEventListener("click", () => {
    if (state.selectedBuilding) {
        showView(buildingMenuView);
    } else {
        showView(buildingView);
    }
});
document.getElementById("backToMenuFromReportsButton").addEventListener("click", () => showView(buildingView));
document.getElementById("reservationButton").addEventListener("click", openReservationView);
document.getElementById("calendarButton").addEventListener("click", openCalendarView);
document.getElementById("adminPanelButton").addEventListener("click", openAdminView);
document.getElementById("reportsButton").addEventListener("click", openReportsView);
notificationsButton.addEventListener("click", openNotificationsView);
loginButton.addEventListener("click", () => {
    state.pendingReservationAfterLogin = false;
    showAuthModal("login");
});
logoutButton.addEventListener("click", logout);
showLoginButton.addEventListener("click", () => setAuthMode("login"));
showRegisterButton.addEventListener("click", () => setAuthMode("register"));
cancelAuthButton.addEventListener("click", () => {
    state.pendingReservationAfterLogin = false;
    hideAuthModal();
});
downloadCsvButton.addEventListener("click", () => {
    window.location.href = "/api/reports/reservations/export-csv";
});
downloadPdfButton.addEventListener("click", exportPdf);

authForm.addEventListener("submit", submitAuth);

floorSelect.addEventListener("change", async (event) => {
    state.selectedFloorId = event.target.value;
    await loadRoomsByFloor(state.selectedFloorId);
});

roomSelect.addEventListener("change", (event) => {
    state.selectedRoomId = event.target.value;
});

searchRoomsButton.addEventListener("click", async (event) => {
    event.preventDefault();
    await searchRooms();
});
reservationForm.addEventListener("submit", createReservation);
adminFloorSelect.addEventListener("change", loadAdminRooms);
adminRoomForm.addEventListener("submit", saveAdminRoom);
clearAdminFormButton.addEventListener("click", resetAdminForm);

loadSavedUser();
loadBuildings();
