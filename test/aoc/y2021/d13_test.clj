(ns aoc.y2021.d13-test
  (:require [aoc.util :as u]
            [aoc.y2021.d13 :refer [part-1]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 13 "example"))

(def input (u/input 2021 13))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    17 example-input
    621 input))
