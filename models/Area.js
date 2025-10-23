const mongoose = require('mongoose');

const SlotSchema = new mongoose.Schema({
  number: Number,
  type: { type: String, enum: ['two-wheeler','four-wheeler','other'], default: 'four-wheeler' },
  occupied: { type: Boolean, default: false }
});

const AreaSchema = new mongoose.Schema({
  name: { type: String, required: true },
  capacity: { type: Number, required: true },
  slots: [SlotSchema]
});

module.exports = mongoose.model('Area', AreaSchema);
