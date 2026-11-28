<?php
require_once __DIR__ . '/config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse('ERROR', 'Method harus POST');
}

$name = trim($_POST['name'] ?? '');
$email = trim($_POST['email'] ?? '');
$password = trim($_POST['password'] ?? '');
$phone = trim($_POST['phone'] ?? '');

if ($name === '' || $email === '' || $password === '' || $phone === '') {
    sendResponse('ERROR', 'Semua kolom registrasi wajib diisi');
}

$check = $conn->prepare("SELECT id FROM users WHERE email = ? LIMIT 1");
$check->bind_param("s", $email);
$check->execute();
if ($check->get_result()->num_rows > 0) {
    sendResponse('ERROR', 'Email sudah terdaftar. Silakan login.');
}

$role = 'customer';

$stmt = $conn->prepare("INSERT INTO users (name, email, password, phone, role) VALUES (?, ?, ?, ?, ?)");
$stmt->bind_param("sssss", $name, $email, $password, $phone, $role);

if (!$stmt->execute()) {
    sendResponse('ERROR', 'Gagal mendaftarkan akun: ' . $stmt->error);
}

$newId = (int)$stmt->insert_id;
$user = [
    'id' => $newId,
    'name' => $name,
    'email' => $email,
    'phone' => $phone,
    'role' => $role,
    'merchant_id' => 0,
    'saved_meals_count' => 0,
    'saved_food_kg' => 0.0,
    'saved_plastic_count' => 0,
    'saved_money_idr' => 0
];

sendResponse('SUCCESS', 'Registrasi berhasil! Selamat datang di SisaRasa.', $user);
