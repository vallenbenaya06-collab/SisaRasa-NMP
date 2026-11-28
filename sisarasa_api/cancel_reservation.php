<?php
require_once __DIR__ . '/config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse('ERROR', 'Method harus POST');
}

$reservationId = (int)($_POST['reservation_id'] ?? 0);
$userId = (int)($_POST['user_id'] ?? 0);

if ($reservationId <= 0 || $userId <= 0) {
    sendResponse('ERROR', 'Parameter tidak lengkap');
}

try {
    $stmt = $conn->prepare("SELECT id, bag_id, quantity, status FROM reservations WHERE id = ? AND user_id = ?");
    $stmt->bind_param("ii", $reservationId, $userId);
    $stmt->execute();
    $res = $stmt->get_result();

    if ($res->num_rows === 0) {
        throw new Exception('Reservasi tidak ditemukan');
    }

    $row = $res->fetch_assoc();
    if ($row['status'] !== 'RESERVED') {
        throw new Exception('Hanya tiket berstatus RESERVED yang dapat dibatalkan');
    }

    $updRes = $conn->prepare("UPDATE reservations SET status = 'CANCELLED' WHERE id = ?");
    $updRes->bind_param("i", $reservationId);
    $updRes->execute();

    $bagId = (int)$row['bag_id'];
    $qty = (int)$row['quantity'];
    $updBag = $conn->prepare("UPDATE rescue_bags SET quota_available = quota_available + ? WHERE id = ?");
    $updBag->bind_param("ii", $qty, $bagId);
    $updBag->execute();

    sendResponse('SUCCESS', 'Reservasi dibatalkan dan kuota toko telah dikembalikan.');
} catch (Exception $e) {
    sendResponse('ERROR', $e->getMessage());
}
