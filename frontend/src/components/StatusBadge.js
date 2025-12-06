import React from 'react';
import { CheckCircle, Clock, XCircle, AlertCircle } from 'lucide-react';

const StatusBadge = ({ status, type = 'kyc' }) => {
  const getStatusConfig = (status, type) => {
    if (type === 'kyc') {
      switch (status) {
        case 'VERIFIED':
          return {
            icon: CheckCircle,
            className: 'badge-success',
            text: 'Verified'
          };
        case 'PENDING':
          return {
            icon: Clock,
            className: 'badge-warning',
            text: 'Pending'
          };
        case 'REJECTED':
          return {
            icon: XCircle,
            className: 'badge-danger',
            text: 'Rejected'
          };
        default:
          return {
            icon: AlertCircle,
            className: 'badge-primary',
            text: status
          };
      }
    }
    
    if (type === 'document') {
      switch (status) {
        case 'VERIFIED':
          return {
            icon: CheckCircle,
            className: 'badge-success',
            text: 'Verified'
          };
        case 'UPLOADED':
          return {
            icon: Clock,
            className: 'badge-primary',
            text: 'Uploaded'
          };
        case 'PROCESSING':
          return {
            icon: Clock,
            className: 'badge-warning',
            text: 'Processing'
          };
        case 'OCR_COMPLETED':
          return {
            icon: CheckCircle,
            className: 'badge-primary',
            text: 'OCR Complete'
          };
        case 'VALIDATED':
          return {
            icon: CheckCircle,
            className: 'badge-success',
            text: 'Validated'
          };
        case 'REJECTED':
          return {
            icon: XCircle,
            className: 'badge-danger',
            text: 'Rejected'
          };
        default:
          return {
            icon: AlertCircle,
            className: 'badge-primary',
            text: status
          };
      }
    }

    return {
      icon: AlertCircle,
      className: 'badge-primary',
      text: status
    };
  };

  const config = getStatusConfig(status, type);
  const Icon = config.icon;

  return (
    <span className={`badge ${config.className}`}>
      <Icon className="w-3 h-3" />
      {config.text}
    </span>
  );
};

export default StatusBadge;