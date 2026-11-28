<?php
require_once __DIR__ . '/config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse('ERROR', 'Method harus POST');
}

$userId = (int)($_POST['user_id'] ?? 0);
$merchantId = (int)($_POST['merchant_id'] ?? 0);
$bagId = (int)($_POST['bag_id'] ?? 0);
$quantity = (int)($_POST['quantity'] ?? 1);
$paymentMethod = trim($_POST['payment_method'] ?? 'QRIS_PREPAY');
$pickupEta = trim($_POST['pickup_eta'] ?? '');
$useOwnContainer = (int)($_POST['use_own_container'] ?? 0);
$allergyNote = trim($_POST['allergy_note'] ?? '-');

if ($userId <= 0 || $merchantId <= 0 || $bagId <= 0 || $quantity <= 0 || $pickupEta === '') {
    sendResponse('ERROR', 'Data pemesanan tidak lengkap');
}

if ($paymentMethod !== 'QRIS_PREPAY' && $paymentMethod !== 'CASH_AT_STORE') {
    $paymentMethod = 'QRIS_PREPAY';
}
if ($allergyNote === '') {
    $allergyNote = '-';
}

try {
    $bagStmt = $conn->prepare("SELECT rb.*, m.allows_byoc, m.byoc_discount_idr, m.name AS merchant_name FROM rescue_bags rb INNER JOIN merchants m ON rb.merchant_id = m.id WHERE rb.id = ? AND rb.merchant_id = ?");
    $bagStmt->bind_param("ii", $bagId, $merchantId);
    $bagStmt->execute();
    $bagRes = $bagStmt->get_result();

    if ($bagRes->num_rows === 0) {
        throw new Exception('Paket Rescue Bag tidak ditemukan');
    }

    $bag = $bagRes->fetch_assoc();
    $available = (int)$bag['quota_available'];
    if ($available < $quantity) {
        throw new Exception("Maaf, sisa kuota hanya $available porsi");
    }

    $newQuota = $available - $quantity;
    $updStmt = $conn->prepare("UPDATE rescue_bags SET quota_available = ? WHERE id = ?");
    $updStmt->bind_param("ii", $newQuota, $bagId);
    $updStmt->execute();

    $origUnit = (int)$bag['original_value_idr'];
    $rescueUnit = (int)$bag['rescue_price_idr'];
    $byocAllowed = (int)$bag['allows_byoc'] === 1;
    $byocUnit = ($useOwnContainer === 1 && $byocAllowed) ? (int)$bag['byoc_discount_idr'] : 0;

    $totalPaid = ($rescueUnit - $byocUnit) * $quantity;
    if ($totalPaid < 0) {
        $totalPaid = 0;
    }
    $moneySaved = ($origUnit * $quantity) - $totalPaid;
    if ($moneySaved < 0) {
        $moneySaved = 0;
    }
    $foodSavedKg = ((float)$bag['weight_kg']) * $quantity;

    $actualByoc = ($useOwnContainer === 1 && $byocAllowed) ? 1 : 0;

    $insStmt = $conn->prepare("INSERT INTO reservations (pickup_code, user_id, merchant_id, bag_id, quantity, payment_method, pickup_eta, use_own_container, allergy_note, total_paid_idr, money_saved_idr, food_saved_kg, status) VALUES (CONCAT('SR-', FLOOR(1000 + RAND() * 9000)), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'RESERVED')");
    $insStmt->bind_param(
        "iiiissisiid",
        $userId,
        $merchantId,
        $bagId,
        $quantity,
        $paymentMethod,
        $pickupEta,
        $actualByoc,
        $allergyNote,
        $totalPaid,
        $moneySaved,
        $foodSavedKg
    );
    if (!$insStmt->execute()) {
        throw new Exception('Gagal menyimpan tiket reservasi');
    }

    $reservationId = (int)$insStmt->insert_id;

    $codeStmt = $conn->prepare("SELECT pickup_code FROM reservations WHERE id = ?");
    $codeStmt->bind_param("i", $reservationId);
    $codeStmt->execute();
    $pickupCode = $codeStmt->get_result()->fetch_assoc()['pickup_code'];

    sendResponse('SUCCESS', 'Klaim Rescue Bag berhasil dikunci!', [
        'id' => $reservationId,
        'pickup_code' => $pickupCode,
        'merchant_name' => $bag['merchant_name'],
        'bag_name' => $bag['bag_name'],
        'quantity' => $quantity,
        'total_paid_idr' => $totalPaid,
        'money_saved_idr' => $moneySaved,
        'food_saved_kg' => $foodSavedKg,
        'status' => 'RESERVED'
    ]);
} catch (Exception $e) {
    sendResponse('ERROR', $e->getMessage());
}
