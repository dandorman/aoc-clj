(ns aoc.y2021.d02-test
  (:require [aoc.util :as u]
            [aoc.y2021.d02 :refer [part-1 part-2]]
            [clojure.test :refer :all]))

(def example-input (u/input 2021 2 "example"))

(def input (u/input 2021 2))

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
