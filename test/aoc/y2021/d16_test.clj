(ns aoc.y2021.d16-test
  (:require [aoc.y2021.d16 :refer [part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def input (data/input 2021 16))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    16 "8A004A801A8002F478"
    12 "620080001611562C8802118E34"
    23 "C0015000016115A2E0802F182340"
    31 "A0016C880162017C3686B18A3D4780"
    1038 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    3 "C200B40A82"
    54 "04005AC33890"
    7 "880086C3E88112"
    9 "CE00C43D881120"
    1 "D8005AC2A8F0"
    0 "F600BC2D8F"
    0 "9C005AC2F8F0"
    1 "9C0141080250320F1802104A08"
    246761930504 input))
