<?php
require_once __DIR__ . '/config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse('ERROR', 'Method harus POST');
}

$merchantId = (int)($_POST['merchant_id'] ?? 0);
$bagId = (int)($_POST['bag_id'] ?? 0);
$quotaAvailable = (int)($_POST['quota_available'] ?? 0);
if ($quotaAvailable < 0) {
    $quotaAvailable = 0;
}

if ($merchantId <= 0) {
    sendResponse('ERROR', 'merchant_id wajib diisi');
}

if ($bagId > 0 && trim($_POST['bag_name'] ?? '') === '') {
    $stmt = $conn->prepare("UPDATE rescue_bags SET quota_available = ? WHERE id = ? AND merchant_id = ?");
    $stmt->bind_param("iii", $quotaAvailable, $bagId, $merchantId);
    if (!$stmt->execute()) {
        sendResponse('ERROR', 'Gagal memperbarui kuota paket');
    }
    sendResponse('SUCCESS', 'Kuota Rescue Bag berhasil diperbarui');
}

$bagName = trim($_POST['bag_name'] ?? '');
$description = trim($_POST['description'] ?? '');
$originalValue = (int)($_POST['original_value_idr'] ?? 0);
$rescuePrice = (int)($_POST['rescue_price_idr'] ?? 0);
$weightKg = (float)($_POST['weight_kg'] ?? 0.6);
$productionTime = trim($_POST['production_time'] ?? '');
$consumeBefore = trim($_POST['consume_before'] ?? '');
$pickupWindow = trim($_POST['pickup_window'] ?? '');
$allergens = trim($_POST['allergens'] ?? '-');
$hygieneVerified = (int)($_POST['hygiene_verified'] ?? 0);
$bagImageUrl = trim($_POST['bag_image_url'] ?? '');

if ($bagName === '' || $description === '' || $originalValue <= 0 || $rescuePrice <= 0 || $productionTime === '' || $consumeBefore === '' || $pickupWindow === '') {
    sendResponse('ERROR', 'Semua detail paket surplus wajib diisi');
}

if ($hygieneVerified !== 1) {
    sendResponse('ERROR', 'Wajib mencentang pernyataan higienitas & kelayakan konsumsi');
}

if ($rescuePrice >= $originalValue) {
    sendResponse('ERROR', 'Harga rescue harus lebih murah daripada nilai asli');
}

if ($bagImageUrl === '') {
    $bagImageUrl = 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600&auto=format&fit=crop';
}

if ($bagId > 0) {
    $stmt = $conn->prepare("UPDATE rescue_bags SET bag_name = ?, description = ?, original_value_idr = ?, rescue_price_idr = ?, weight_kg = ?, quota_available = ?, production_time = ?, consume_before = ?, pickup_window = ?, allergens = ?, hygiene_verified = ?, bag_image_url = ? WHERE id = ? AND merchant_id = ?");
    $stmt->bind_param(
        "ssiidissssisii",
        $bagName,
        $description,
        $originalValue,
        $rescuePrice,
        $weightKg,
        $quotaAvailable,
        $productionTime,
        $consumeBefore,
        $pickupWindow,
        $allergens,
        $hygieneVerified,
        $bagImageUrl,
        $bagId,
        $merchantId
    );
    if (!$stmt->execute()) {
        sendResponse('ERROR', 'Gagal memperbarui Rescue Bag');
    }
    sendResponse('SUCCESS', 'Paket Rescue Bag berhasil diperbarui!');
}

$stmt = $conn->prepare("INSERT INTO rescue_bags (merchant_id, bag_name, description, original_value_idr, rescue_price_idr, weight_kg, quota_available, production_time, consume_before, pickup_window, allergens, hygiene_verified, bag_image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
$stmt->bind_param(
    "issiidissssis",
    $merchantId,
    $bagName,
    $description,
    $originalValue,
    $rescuePrice,
    $weightKg,
    $quotaAvailable,
    $productionTime,
    $consumeBefore,
    $pickupWindow,
    $allergens,
    $hygieneVerified,
    $bagImageUrl
);

if (!$stmt->execute()) {
    sendResponse('ERROR', 'Gagal menambahkan Rescue Bag: ' . $stmt->error);
}

sendResponse('SUCCESS', 'Rescue Bag baru berhasil dipublikasikan!', ['bag_id' => (int)$stmt->insert_id]);
