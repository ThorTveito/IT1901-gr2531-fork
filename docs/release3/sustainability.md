# Sustainability Reflection

This document examines PayBack's sustainability impacts across social, environmental, and economic dimensions. Rather than simply highlighting positive aspects, we critically assess both our current achievements and significant areas where the application could be substantially improved to better align with sustainability principles.

## Social Sustainability

### Current Strengths

Our app promotes social sustainability by encouraging collaboration and fairness among friends, family, and groups. By providing a transparent platform for expense tracking and settlements, PayBack reduces potential conflicts and misunderstandings related to shared costs. The application supports healthy social relationships by ensuring financial accountability and trust.

### Areas for Improvement

**Accessibility Limitations**: The application currently lacks comprehensive accessibility features for users with disabilities. We do not provide:
- Screen reader support or ARIA labels
- Keyboard-only navigation for all features
- High-contrast themes or customizable color schemes
- Text-to-speech functionality
- Multi-language support for non-English speakers

## Environmental Sustainability

### Current Strengths

The digital nature of PayBack eliminates the need for paper-based expense tracking and reduces the necessity for in-person meetings to settle finances, thereby minimizing transportation-related emissions.

### Critical Weaknesses and Improvement Opportunities

**1. Inefficient Data Storage Architecture**

Our current implementation uses plain JSON file storage (`Active_pools.json`) with significant sustainability drawbacks:

- **Full File Rewrites**: Every update requires reading the entire file, deserializing all pools, modifying one entry, and rewriting the complete file. This is computationally wasteful.
- **No Indexing**: Linear search through all pools for every operation (O(n) complexity).
- **Memory Inefficiency**: Loading all pools into memory regardless of actual query needs.
- **Storage Bloat**: Pretty-printed JSON with indentation increases file size by approximately 30-40%.
- **No Compression**: Text-based storage without compression wastes disk space and I/O bandwidth.

**Recommendation**: Migrate to a proper database system (PostgreSQL, MongoDB, or SQLite) which would provide:
- Partial updates without full data reloads
- Connection pooling to reduce overhead
- Compressed storage

**2. Redundant API Calls**

The web client makes separate HTTP requests for each operation without:
- Request batching or multiplexing
- Client-side caching strategies

**Recommendation**: Implement request batching, client-side caching with proper invalidation.

**4. No Energy Monitoring**

We have no metrics or monitoring for:
- Server CPU/memory usage per request
- Database query performance
- API response times
- Energy consumption patterns

**Recommendation**: Implement application performance monitoring (APM) to identify and optimize energy-intensive operations.

## Economic Sustainability

### Current Strengths

PayBack helps users track spending and promotes financial awareness, potentially reducing unnecessary consumption. The application avoids advertisement-driven revenue models that incentivize excessive data collection.

## Conclusion

While PayBack provides some social and economic sustainability benefits, our current technical implementation has significant environmental sustainability shortcomings. The use of inefficient JSON file storage, redundant API calls, dual UI maintenance, and unoptimized build processes create unnecessary energy consumption and resource waste.