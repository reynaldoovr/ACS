import 'package:http/http.dart' as http;
import 'dart:convert' as convert;
import 'tree.dart';
import 'package:intl/intl.dart';

final DateFormat DATEFORMATTER = DateFormat('yyyy-MM-ddThh:mm');

const String BASE_URL = "http://localhost:8080";

Future<String> sendRequest(Uri uri) async {
  final response = await http.get(uri);
  if (response.statusCode == 200) {
    print("statusCode= ${response.statusCode}");
    print(response.body);
    return response.body;
  } else {
    print("statusCode= ${response.statusCode}");
    throw Exception('Failed to get response from $uri');
  }
}

Future<Tree> getTree(String areaId) async {
  final Uri uri = Uri.parse("$BASE_URL/get_children?$areaId");
  final String responseBody = await sendRequest(uri);
  final Map<String, dynamic> decoded = convert.jsonDecode(responseBody);
  print('Decoded Tree: $decoded');
  return Tree(decoded);
}