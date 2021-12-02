(ns aoc.y2021.d02-test
  (:require [aoc.y2021.d02 :refer [parse-input part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer :all]))

(def example-input
  [[:forward 5]
   [:down 5]
   [:forward 8]
   [:up 3]
   [:down 8]
   [:forward 2]])

(def input (parse-input (data/input 2021 2)))

(deftest part-1-test
  (are [product commands]
    (= product (part-1 commands))
    150 example-input
    1694130 input))

(deftest part-2-test
  (are [product commands]
    (= product (part-2 commands))
    900 example-input
    1698850445 input))
