<?php
require_once __DIR__ . '/config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse('ERROR', 'Method harus POST');
}

$reservationId = (int)($_POST['reservation_id'] ?? 0);
$merchantId = (int)($_POST['merchant_id'] ?? 0);
$action = trim($_POST['action'] ?? '');

if ($reservationId <= 0 || $merchantId <= 0 || ($action !== 'COMPLETE' && $action !== 'REJECT')) {
    sendResponse('ERROR', 'Parameter verifikasi tidak valid');
}

try {
    $stmt = $conn->prepare("SELECT * FROM reservations WHERE id = ? AND merchant_id = ?");
    $stmt->bind_param("ii", $reservationId, $merchantId);
    $stmt->execute();
    $res = $stmt->get_result();

    if ($res->num_rows === 0) {
        throw new Exception('Tiket reservasi tidak ditemukan');
    }

    $r = $res->fetch_assoc();
    if ($r['status'] !== 'RESERVED') {
        throw new Exception('Tiket sudah diproses sebelumnya');
    }

    if ($action === 'COMPLETE') {
        $upd = $conn->prepare("UPDATE reservations SET status = 'COMPLETED' WHERE id = ?");
        $upd->bind_param("i", $reservationId);
        $upd->execute();

        $userId = (int)$r['user_id'];
        $qty = (int)$r['quantity'];
        $kg = (float)$r['food_saved_kg'];
        $plastic = ((int)$r['use_own_container'] === 1) ? $qty : 0;
        $savedIdr = (int)$r['money_saved_idr'];

        $uUpd = $conn->prepare("UPDATE users SET saved_meals_count = saved_meals_count + ?, saved_food_kg = saved_food_kg + ?, saved_plastic_count = saved_plastic_count + ?, saved_money_idr = saved_money_idr + ? WHERE id = ?");
        $uUpd->bind_param("idiii", $qty, $kg, $plastic, $savedIdr, $userId);
        $uUpd->execute();

        sendResponse('SUCCESS', 'Pickup berhasil diverifikasi! Eco-Impact pembeli telah diperbarui.');
    } else {
        $upd = $conn->prepare("UPDATE reservations SET status = 'CANCELLED' WHERE id = ?");
        $upd->bind_param("i", $reservationId);
        $upd->execute();

        $bagId = (int)$r['bag_id'];
        $qty = (int)$r['quantity'];
        $bUpd = $conn->prepare("UPDATE rescue_bags SET quota_available = quota_available + ? WHERE id = ?");
        $bUpd->bind_param("ii", $qty, $bagId);
        $bUpd->execute();

        sendResponse('SUCCESS', 'Tiket ditolak dan kuota dikembalikan ke etalase toko.');
    }
} catch (Exception $e) {
    sendResponse('ERROR', $e->getMessage());
}
