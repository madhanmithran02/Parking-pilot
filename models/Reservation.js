const mongoose = require('mongoose');

const ReservationSchema = new mongoose.Schema({
  user: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  area: { type: mongoose.Schema.Types.ObjectId, ref: 'Area', required: true },
  slotNumber: Number,
  vehicleReg: String,
  vehicleType: String,
  startAt: Date,
  endAt: Date,
  createdAt: { type: Date, default: Date.now },
  qrId: { type: String, unique: true },
  enteredAt: Date,
  exitedAt: Date,
  fineAmount: { type: Number, default: 0 },
  status: { type: String, enum: ['reserved','active','completed','cancelled'], default: 'reserved' },
  audit: [{ ts: Date, action: String, meta: Object }]
});

module.exports = mongoose.model('Reservation', ReservationSchema);
