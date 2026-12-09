// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
export const schema = {
  "sellers": [
    {
      "name": "sellerName",
      "type": "text",
      "required": true
    },
    {
      "name": "businessName",
      "type": "text",
      "required": true
    },
    {
      "name": "email",
      "type": "text",
      "required": true
    },
    {
      "name": "phoneNumber",
      "type": "text",
      "required": true
    },
    {
      "name": "businessAddress",
      "type": "text",
      "required": true
    },
    {
      "name": "registrationDate",
      "type": "date",
      "required": true
    },
    {
      "name": "status",
      "type": "text",
      "required": true,
      "options": [
        "Active",
        "Inactive"
      ]
    }
  ],
  "products": [
    {
      "name": "productName",
      "type": "text",
      "required": true
    },
    {
      "name": "description",
      "type": "text",
      "required": true
    },
    {
      "name": "category",
      "type": "text",
      "required": true
    },
    {
      "name": "price",
      "type": "number",
      "required": true
    },
    {
      "name": "quantity",
      "type": "number",
      "required": true
    },
    {
      "name": "imageUrl",
      "type": "text",
      "required": false
    },
    {
      "name": "sellerId",
      "type": "text",
      "required": true
    },
    {
      "name": "status",
      "type": "text",
      "required": true,
      "options": [
        "Available",
        "Out of Stock",
        "Discontinued"
      ]
    }
  ],
  "customers": [
    {
      "name": "firstName",
      "type": "text",
      "required": true
    },
    {
      "name": "lastName",
      "type": "text",
      "required": true
    },
    {
      "name": "email",
      "type": "text",
      "required": true
    },
    {
      "name": "phoneNumber",
      "type": "text",
      "required": true
    },
    {
      "name": "shippingAddress",
      "type": "text",
      "required": true
    },
    {
      "name": "city",
      "type": "text",
      "required": true
    },
    {
      "name": "country",
      "type": "text",
      "required": false
    }
  ],
  "orders": [
    {
      "name": "customerId",
      "type": "text",
      "required": true
    },
    {
      "name": "items",
      "type": "items",
      "required": true
    },
    {
      "name": "shippingAddress",
      "type": "text",
      "required": true
    }
  ]
};
export const statuses = ["Placed","Processing","Shipped","Delivered","Cancelled"];
export const total=(items,products)=>items.reduce((sum,i)=>sum+(Number(products.find(p=>p.id===i.productId)?.price)||0)*(Number(i.quantity)||0),0);