export function formatAddress(streetname, postcode, city) {
    let address = '';

    if (streetname) {
        address += streetname + ', ';
    }

    if (postcode) {
        address += postcode + ' ';
    }

    address += city ?? 'Wien';

    return address;
}