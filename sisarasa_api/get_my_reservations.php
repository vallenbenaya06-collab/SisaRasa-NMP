<?php
require_once __DIR__ . '/config.php';

$userId = (int)($_GET['user_id'] ?? 0);
if ($userId <= 0) {
    sendResponse('ERROR', 'user_id wajib diisi');
}

$userStmt = $conn->prepare("SELECT id, name, email, phone, role, merchant_id, saved_meals_count, saved_food_kg, saved_plastic_count, saved_money_idr FROM users WHERE id = ? LIMIT 1");
$userStmt->bind_param("i", $userId);
$userStmt->execute();
$userRes = $userStmt->get_result();
$userStats = $userRes->num_rows > 0 ? $userRes->fetch_assoc() : null;

if ($userStats !== null) {
    $userStats['id'] = (int)$userStats['id'];
    $userStats['merchant_id'] = $userStats['merchant_id'] !== null ? (int)$userStats['merchant_id'] : 0;
    $userStats['saved_meals_count'] = (int)$userStats['saved_meals_count'];
    $userStats['saved_food_kg'] = (float)$userStats['saved_food_kg'];
    $userStats['saved_plastic_count'] = (int)$userStats['saved_plastic_count'];
    $userStats['saved_money_idr'] = (int)$userStats['saved_money_idr'];
}

$sql = "SELECT r.*, m.name AS merchant_name, m.address AS merchant_address, m.phone_store AS merchant_phone,
               m.latitude AS merchant_lat, m.longitude AS merchant_lng, m.closing_time,
               rb.bag_name, rb.pickup_window, rb.bag_image_url
        FROM reservations r
        INNER JOIN merchants m ON r.merchant_id = m.id
        INNER JOIN rescue_bags rb ON r.bag_id = rb.id
        WHERE r.user_id = ?
        ORDER BY FIELD(r.status, 'RESERVED', 'COMPLETED', 'CANCELLED'), r.id DESC";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $userId);
$stmt->execute();
$res = $stmt->get_result();

$list = [];
while ($row = $res->fetch_assoc()) {
    $list[] = [
        'id' => (int)$row['id'],
        'pickup_code' => $row['pickup_code'],
        'user_id' => (int)$row['user_id'],
        'merchant_id' => (int)$row['merchant_id'],
        'bag_id' => (int)$row['bag_id'],
        'quantity' => (int)$row['quantity'],
        'payment_method' => $row['payment_method'],
        'pickup_eta' => $row['pickup_eta'],
        'use_own_container' => (int)$row['use_own_container'],
        'allergy_note' => $row['allergy_note'],
        'total_paid_idr' => (int)$row['total_paid_idr'],
        'money_saved_idr' => (int)$row['money_saved_idr'],
        'food_saved_kg' => (float)$row['food_saved_kg'],
        'status' => $row['status'],
        'created_at' => $row['created_at'],
        'merchant_name' => $row['merchant_name'],
        'merchant_address' => $row['merchant_address'],
        'merchant_phone' => $row['merchant_phone'],
        'merchant_lat' => (float)$row['merchant_lat'],
        'merchant_lng' => (float)$row['merchant_lng'],
        'closing_time' => $row['closing_time'],
        'bag_name' => $row['bag_name'],
        'pickup_window' => $row['pickup_window'],
        'bag_image_url' => $row['bag_image_url']
    ];
}

echo json_encode([
    'result' => 'SUCCESS',
    'message' => 'Data tiket reservasi berhasil diambil',
    'data' => $list,
    'user_stats' => $userStats
]);
