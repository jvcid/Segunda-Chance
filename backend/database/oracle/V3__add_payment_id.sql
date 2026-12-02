ALTER TABLE pedidos
ADD mercadopago_pagamento_id NUMBER(19);

ALTER TABLE pedidos
ADD CONSTRAINT uk_pedidos_mp_pagamento
UNIQUE (mercadopago_pagamento_id);
