<?php
require_once __DIR__ . '/config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse('ERROR', 'Method harus POST');
}

$email = trim($_POST['email'] ?? '');
$password = trim($_POST['password'] ?? '');

if ($email === '' || $password === '') {
    sendResponse('ERROR', 'Email dan password wajib diisi');
}

$stmt = $conn->prepare("SELECT id, name, email, password, phone, role, merchant_id, saved_meals_count, saved_food_kg, saved_plastic_count, saved_money_idr FROM users WHERE email = ? LIMIT 1");
$stmt->bind_param("s", $email);
$stmt->execute();
$res = $stmt->get_result();

if ($res->num_rows === 0) {
    sendResponse('ERROR', 'Email tidak ditemukan');
}

$user = $res->fetch_assoc();
if ($user['password'] !== $password) {
    sendResponse('ERROR', 'Password salah');
}

$data = [
    'id' => (int)$user['id'],
    'name' => $user['name'],
    'email' => $user['email'],
    'phone' => $user['phone'],
    'role' => $user['role'],
    'merchant_id' => $user['merchant_id'] !== null ? (int)$user['merchant_id'] : 0,
    'saved_meals_count' => (int)$user['saved_meals_count'],
    'saved_food_kg' => (float)$user['saved_food_kg'],
    'saved_plastic_count' => (int)$user['saved_plastic_count'],
    'saved_money_idr' => (int)$user['saved_money_idr']
];

sendResponse('SUCCESS', 'Login berhasil', $data);
